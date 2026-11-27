/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import {
  RetentionState,
  canClaimDailyLogin,
  canClaimFreeDailyBooster,
  getLocalDateKey,
} from './retention';

export const NOTIFICATION_STORAGE_KEY = 'stickman_pro_notifications_v1';

export type NotificationCategory = 'booster' | 'reward' | 'milestone' | 'reminder';
export type NotificationActionTarget = 'boosters' | 'missions' | 'crates' | 'wheel';

export interface GameNotificationItem {
  id: string;
  title: string;
  body: string;
  category: NotificationCategory;
  createdAt: number;
  read: boolean;
  actionTarget?: NotificationActionTarget;
}

export interface NotificationCenterState {
  enabled: boolean;
  dailyReminderEnabled: boolean;
  lastDailySeedDate: string | null;
  items: GameNotificationItem[];
}

export interface AndroidNotificationsBridge {
  isAndroidApp?: () => boolean;
  hasPermission?: () => boolean;
  requestPermission?: (sendWelcomeIfGranted: boolean) => void;
  showNotification?: (title: string, body: string, channelType: string) => void;
  scheduleDailyReminder?: (enabled: boolean, title: string, body: string) => void;
}

declare global {
  interface Window {
    AndroidNotifications?: AndroidNotificationsBridge;
    __onAndroidNotificationPermissionResult?: (granted: boolean) => void;
  }
}

export function isAndroidNotificationBridgeAvailable(): boolean {
  return (
    typeof window !== 'undefined' &&
    Boolean(window.AndroidNotifications && window.AndroidNotifications.isAndroidApp?.())
  );
}

export function hasSystemNotificationPermission(): boolean {
  if (typeof window === 'undefined') return false;
  if (isAndroidNotificationBridgeAvailable()) {
    try {
      return Boolean(window.AndroidNotifications?.hasPermission?.());
    } catch {
      return false;
    }
  }
  if ('Notification' in window) {
    return Notification.permission === 'granted';
  }
  return true;
}

export function requestSystemNotificationPermission(
  sendWelcomeIfGranted: boolean = false
): Promise<boolean> {
  if (typeof window === 'undefined') return Promise.resolve(false);
  if (isAndroidNotificationBridgeAvailable()) {
    return new Promise<boolean>((resolve) => {
      let settled = false;
      const timer = window.setTimeout(() => {
        if (!settled) {
          settled = true;
          resolve(hasSystemNotificationPermission());
        }
      }, 8000);
      window.__onAndroidNotificationPermissionResult = (granted: boolean) => {
        if (!settled) {
          settled = true;
          window.clearTimeout(timer);
          resolve(Boolean(granted));
        }
      };
      try {
        window.AndroidNotifications?.requestPermission?.(sendWelcomeIfGranted);
      } catch {
        if (!settled) {
          settled = true;
          window.clearTimeout(timer);
          resolve(false);
        }
      }
    });
  }
  if ('Notification' in window && typeof Notification.requestPermission === 'function') {
    if (Notification.permission === 'granted') return Promise.resolve(true);
    if (Notification.permission === 'denied') return Promise.resolve(false);
    return Notification.requestPermission().then((res) => res === 'granted').catch(() => false);
  }
  return Promise.resolve(true);
}

export function createInitialNotificationState(): NotificationCenterState {
  return {
    enabled: true,
    dailyReminderEnabled: true,
    lastDailySeedDate: null,
    items: [],
  };
}

export function loadNotificationState(): NotificationCenterState {
  try {
    const raw = localStorage.getItem(NOTIFICATION_STORAGE_KEY);
    if (!raw) return createInitialNotificationState();
    const parsed = JSON.parse(raw) as Partial<NotificationCenterState>;
    return {
      enabled: parsed.enabled !== undefined ? Boolean(parsed.enabled) : true,
      dailyReminderEnabled:
        parsed.dailyReminderEnabled !== undefined ? Boolean(parsed.dailyReminderEnabled) : true,
      lastDailySeedDate:
        typeof parsed.lastDailySeedDate === 'string' ? parsed.lastDailySeedDate : null,
      items: Array.isArray(parsed.items) ? parsed.items.slice(0, 25) : [],
    };
  } catch {
    return createInitialNotificationState();
  }
}

export function saveNotificationState(state: NotificationCenterState): void {
  try {
    localStorage.setItem(NOTIFICATION_STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota issues
  }
}

export function syncAndroidDailyReminderSchedule(state: NotificationCenterState): void {
  if (!isAndroidNotificationBridgeAvailable()) return;
  try {
    const shouldSchedule = state.enabled && state.dailyReminderEnabled;
    window.AndroidNotifications?.scheduleDailyReminder?.(
      shouldSchedule,
      '1.5X Daily Coins & Rewards Ready!',
      'Claim your free 1.5X Daily Coin Booster, Login Drop, and Supply Spin in Stickman Pro Combat.'
    );
  } catch {
    // Ignore bridge failures
  }
}

export function dispatchSystemNotification(
  title: string,
  body: string,
  channelType: 'daily_rewards' | 'match_alerts' = 'match_alerts'
): void {
  if (typeof window === 'undefined') return;
  if (isAndroidNotificationBridgeAvailable()) {
    try {
      window.AndroidNotifications?.showNotification?.(title, body, channelType);
    } catch {
      // Ignore bridge error
    }
    return;
  }
  if ('Notification' in window && Notification.permission === 'granted') {
    try {
      new Notification(title, { body });
    } catch {
      // Ignore browser notification restrictions
    }
  }
}

export function pushNotification(
  state: NotificationCenterState,
  input: {
    title: string;
    body: string;
    category: NotificationCategory;
    actionTarget?: NotificationActionTarget;
  },
  options: { sendOsPush?: boolean; nowMs?: number } = {}
): { nextState: NotificationCenterState; addedItem: GameNotificationItem | null } {
  const now = options.nowMs ?? Date.now();
  const recentDuplicate = state.items.find(
    (item) =>
      item.title === input.title &&
      item.body === input.body &&
      now - item.createdAt < 15_000
  );
  if (recentDuplicate) {
    return { nextState: state, addedItem: null };
  }

  const newItem: GameNotificationItem = {
    id: `notif_${now}_${Math.random().toString(36).slice(2, 7)}`,
    title: input.title,
    body: input.body,
    category: input.category,
    createdAt: now,
    read: false,
    actionTarget: input.actionTarget,
  };

  const nextState: NotificationCenterState = {
    ...state,
    items: [newItem, ...state.items].slice(0, 25),
  };
  saveNotificationState(nextState);

  if (state.enabled && options.sendOsPush !== false) {
    const channel =
      input.category === 'booster' || input.category === 'reminder' || input.category === 'reward'
        ? 'daily_rewards'
        : 'match_alerts';
    dispatchSystemNotification(input.title, input.body, channel);
  }

  return { nextState, addedItem: newItem };
}

export function syncDailyNotifications(
  state: NotificationCenterState,
  retention: RetentionState,
  dateKey: string = getLocalDateKey(),
  nowMs: number = Date.now()
): NotificationCenterState {
  if (state.lastDailySeedDate === dateKey) {
    return state;
  }

  let working: NotificationCenterState = {
    ...state,
    lastDailySeedDate: dateKey,
  };

  if (canClaimFreeDailyBooster(retention, dateKey)) {
    const res = pushNotification(
      working,
      {
        title: 'PROTECT YOUR RANKING! XP WAITING',
        body: 'Come play! Your XP is waiting and rivals are closing in. Claim your 1.5X Booster and defend your tier.',
        category: 'reminder',
        actionTarget: 'boosters',
      },
      { sendOsPush: false, nowMs }
    );
    working = res.nextState;
  }

  if (canClaimDailyLogin(retention, dateKey)) {
    const res = pushNotification(
      working,
      {
        title: 'DAILY LOGIN SUPPLY DROP AVAILABLE',
        body: 'Claim today’s coin streak reward & free Supply Wheel Spin.',
        category: 'reward',
        actionTarget: 'missions',
      },
      { sendOsPush: false, nowMs: nowMs + 1 }
    );
    working = res.nextState;
  }

  if ((retention.pendingCrates?.length ?? 0) > 0) {
    const res = pushNotification(
      working,
      {
        title: `${retention.pendingCrates.length} MYSTERY CRATE WAITING`,
        body: 'Crack open your pending Victory Crate for Coins, Spin Tokens & Boosters.',
        category: 'milestone',
        actionTarget: 'crates',
      },
      { sendOsPush: false, nowMs: nowMs + 2 }
    );
    working = res.nextState;
  }

  saveNotificationState(working);
  syncAndroidDailyReminderSchedule(working);
  return working;
}

export function markAllNotificationsRead(state: NotificationCenterState): NotificationCenterState {
  const nextState: NotificationCenterState = {
    ...state,
    items: state.items.map((item) => ({ ...item, read: true })),
  };
  saveNotificationState(nextState);
  return nextState;
}

export function markNotificationRead(
  state: NotificationCenterState,
  id: string
): NotificationCenterState {
  const nextState: NotificationCenterState = {
    ...state,
    items: state.items.map((item) => (item.id === id ? { ...item, read: true } : item)),
  };
  saveNotificationState(nextState);
  return nextState;
}

export function clearAllNotifications(state: NotificationCenterState): NotificationCenterState {
  const nextState: NotificationCenterState = {
    ...state,
    items: [],
  };
  saveNotificationState(nextState);
  return nextState;
}

export function getUnreadNotificationCount(state: NotificationCenterState): number {
  return state.items.filter((i) => !i.read).length;
}

export function formatRelativeTime(createdAt: number, nowMs: number = Date.now()): string {
  const diffSec = Math.max(0, Math.floor((nowMs - createdAt) / 1000));
  if (diffSec < 60) return 'JUST NOW';
  const diffMin = Math.floor(diffSec / 60);
  if (diffMin < 60) return `${diffMin}M AGO`;
  const diffHr = Math.floor(diffMin / 60);
  if (diffHr < 24) return `${diffHr}H AGO`;
  const diffDay = Math.floor(diffHr / 24);
  return `${diffDay}D AGO`;
}
