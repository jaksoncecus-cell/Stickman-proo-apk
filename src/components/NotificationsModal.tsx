/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React from 'react';
import { motion, AnimatePresence } from 'motion/react';
import {
  Bell,
  BellOff,
  BellRing,
  CheckCheck,
  Gift,
  Sparkles,
  Trash2,
  Trophy,
  X,
  Zap,
} from 'lucide-react';
import {
  GameNotificationItem,
  NotificationActionTarget,
  NotificationCenterState,
  formatRelativeTime,
} from '../game/notifications';
import { soundFx } from '../game/soundEffects';

interface NotificationsModalProps {
  isOpen: boolean;
  state: NotificationCenterState;
  hasOsPermission: boolean;
  isAndroidApp: boolean;
  rightDeadZonePx?: number;
  onClose: () => void;
  onToggleEnabled: () => void;
  onToggleDailyReminder: () => void;
  onRequestPermission: () => void;
  onSendTestNotification: () => void;
  onMarkAllRead: () => void;
  onClearAll: () => void;
  onActionClick: (item: GameNotificationItem, target?: NotificationActionTarget) => void;
}

function getCategoryStyle(category: GameNotificationItem['category']) {
  if (category === 'booster') {
    return {
      label: 'DAILY BOOSTER',
      color: '#fbbf24',
      icon: <Zap className="w-4 h-4 text-amber-300" />,
    };
  }
  if (category === 'milestone') {
    return {
      label: 'MILESTONE',
      color: '#38bdf8',
      icon: <Trophy className="w-4 h-4 text-sky-300" />,
    };
  }
  if (category === 'reminder') {
    return {
      label: 'REMINDER',
      color: '#f472b6',
      icon: <BellRing className="w-4 h-4 text-fuchsia-300" />,
    };
  }
  return {
    label: 'REWARD DROP',
    color: '#34d399',
    icon: <Gift className="w-4 h-4 text-emerald-300" />,
  };
}

function getActionLabel(target?: NotificationActionTarget): string {
  if (target === 'boosters') return 'OPEN BOOSTERS';
  if (target === 'missions') return 'OPEN MISSIONS';
  if (target === 'crates') return 'OPEN CRATES';
  if (target === 'wheel') return 'SPIN WHEEL';
  return 'VIEW';
}

export const NotificationsModal: React.FC<NotificationsModalProps> = ({
  isOpen,
  state,
  hasOsPermission,
  isAndroidApp,
  rightDeadZonePx = 0,
  onClose,
  onToggleEnabled,
  onToggleDailyReminder,
  onRequestPermission,
  onSendTestNotification,
  onMarkAllRead,
  onClearAll,
  onActionClick,
}) => {
  const unreadCount = state.items.filter((i) => !i.read).length;

  return (
    <AnimatePresence>
      {isOpen && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.16 }}
          className="fixed inset-0 z-50 flex items-center justify-center p-2.5 sm:p-4 bg-black/88 select-none box-border"
          style={rightDeadZonePx > 0 ? { paddingRight: `${rightDeadZonePx + 12}px` } : undefined}
        >
          <motion.div
            role="dialog"
            aria-modal="true"
            aria-labelledby="notifications-modal-title"
            initial={{ opacity: 0, scale: 0.94, y: 16 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.96, y: 8 }}
            transition={{ type: 'spring', stiffness: 360, damping: 28 }}
            className="relative w-full max-w-xl bg-[#0a0d16] border-2 border-sky-400/65 arcade-chamfer p-4 sm:p-5 shadow-2xl text-white max-h-[88dvh] overflow-y-auto"
          >
            <button
              type="button"
              onClick={onClose}
              aria-label="Close Notifications Center"
              className="absolute top-4 right-4 w-8 h-8 arcade-chamfer-sm bg-slate-800 hover:bg-amber-400 hover:text-slate-950 text-slate-300 flex items-center justify-center transition-colors cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>

            {/* Header */}
            <div className="flex items-center gap-3 pr-10 pb-3 border-b border-slate-800">
              <div className="w-10 h-10 arcade-chamfer-sm bg-gradient-to-br from-sky-400 to-indigo-500 flex items-center justify-center text-slate-950 shrink-0 shadow-lg shadow-sky-500/20">
                <Bell className="w-5 h-5" />
              </div>
              <div className="min-w-0">
                <h2
                  id="notifications-modal-title"
                  className="font-display font-black italic text-xl sm:text-2xl uppercase tracking-wide text-white leading-none"
                >
                  NOTIFICATIONS &amp; ALERTS
                </h2>
                <p className="text-[11px] font-num text-slate-400 mt-1">
                  {unreadCount > 0 ? `${unreadCount} UNREAD` : 'ALL CAUGHT UP'} · DAILY BOOSTERS &amp; MILESTONES
                </p>
              </div>
            </div>

            {/* Preferences & OS Permission Bar */}
            <div className="mt-3 p-3 bg-[#070a12] border border-slate-800 arcade-chamfer-sm space-y-2.5">
              <div className="flex items-center justify-between gap-3">
                <div className="min-w-0">
                  <div className="text-xs font-display font-extrabold uppercase tracking-wider text-sky-300 flex items-center gap-1.5">
                    {state.enabled ? <Bell className="w-3.5 h-3.5" /> : <BellOff className="w-3.5 h-3.5 text-slate-500" />}
                    <span>Arena &amp; Booster Alerts</span>
                  </div>
                  <div className="text-[10px] font-body text-slate-400">
                    Notify when 1.5X Daily Boosters, Crates, or Rank Ups trigger.
                  </div>
                </div>
                <button
                  type="button"
                  data-testid="toggle-notifications-enabled"
                  onClick={() => {
                    soundFx.playUiClick();
                    onToggleEnabled();
                  }}
                  className={`px-3 py-1 arcade-chamfer-sm font-num font-black text-[10px] uppercase border cursor-pointer shrink-0 ${
                    state.enabled
                      ? 'bg-emerald-500/20 border-emerald-400 text-emerald-200'
                      : 'bg-slate-900 border-slate-700 text-slate-400'
                  }`}
                >
                  {state.enabled ? 'ON' : 'OFF'}
                </button>
              </div>

              <div className="flex items-center justify-between gap-3 pt-2 border-t border-slate-800/80">
                <div className="min-w-0">
                  <div className="text-xs font-display font-extrabold uppercase tracking-wider text-amber-300 flex items-center gap-1.5">
                    <Sparkles className="w-3.5 h-3.5" />
                    <span>Daily 1.5X Booster Reminder</span>
                  </div>
                  <div className="text-[10px] font-body text-slate-400">
                    {isAndroidApp
                      ? 'Schedules a daily Android reminder when fresh 1.5X Coins & Login drops arrive.'
                      : 'Shows daily alert banner when fresh 1.5X Coins & Login drops arrive.'}
                  </div>
                </div>
                <button
                  type="button"
                  data-testid="toggle-daily-reminder"
                  onClick={() => {
                    soundFx.playUiClick();
                    onToggleDailyReminder();
                  }}
                  className={`px-3 py-1 arcade-chamfer-sm font-num font-black text-[10px] uppercase border cursor-pointer shrink-0 ${
                    state.dailyReminderEnabled
                      ? 'bg-amber-500/20 border-amber-400 text-amber-200'
                      : 'bg-slate-900 border-slate-700 text-slate-400'
                  }`}
                >
                  {state.dailyReminderEnabled ? 'ON' : 'OFF'}
                </button>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-slate-800/80">
                <span className="text-[10px] font-num text-slate-400">
                  DEVICE PUSH:{' '}
                  <strong className={hasOsPermission ? 'text-emerald-300' : 'text-amber-300'}>
                    {hasOsPermission ? 'ALLOWED' : 'PERMISSION NEEDED'}
                  </strong>
                </span>
                <div className="flex items-center gap-1.5">
                  {!hasOsPermission && (
                    <button
                      type="button"
                      data-testid="btn-allow-os-notifications"
                      onClick={() => {
                        soundFx.playUiClick();
                        onRequestPermission();
                      }}
                      className="px-2.5 py-1 arcade-chamfer-sm bg-amber-400 hover:bg-amber-300 text-slate-950 font-num font-black text-[10px] uppercase cursor-pointer"
                    >
                      ALLOW ALERTS
                    </button>
                  )}
                  <button
                    type="button"
                    data-testid="btn-send-test-notification"
                    onClick={() => {
                      soundFx.playUiClick();
                      onSendTestNotification();
                    }}
                    className="px-2.5 py-1 arcade-chamfer-sm bg-sky-500/20 hover:bg-sky-500/35 border border-sky-400/60 text-sky-200 font-num font-black text-[10px] uppercase cursor-pointer"
                  >
                    TEST ALERT
                  </button>
                </div>
              </div>
            </div>

            {/* Feed Controls */}
            <div className="flex items-center justify-between gap-2 mt-3.5 mb-2">
              <span className="text-[10px] font-num font-bold uppercase tracking-widest text-slate-400">
                RECENT ACTIVITY ({state.items.length})
              </span>
              <div className="flex items-center gap-1.5">
                {unreadCount > 0 && (
                  <button
                    type="button"
                    onClick={() => {
                      soundFx.playUiClick();
                      onMarkAllRead();
                    }}
                    className="px-2.5 py-1 arcade-chamfer-sm bg-slate-900 hover:bg-slate-800 border border-slate-700 text-slate-200 font-num font-bold text-[10px] uppercase cursor-pointer flex items-center gap-1"
                  >
                    <CheckCheck className="w-3 h-3 text-emerald-400" />
                    <span>MARK READ</span>
                  </button>
                )}
                {state.items.length > 0 && (
                  <button
                    type="button"
                    onClick={() => {
                      soundFx.playUiClick();
                      onClearAll();
                    }}
                    className="px-2.5 py-1 arcade-chamfer-sm bg-slate-900 hover:bg-rose-950/60 border border-slate-700 hover:border-rose-500/50 text-slate-300 hover:text-rose-200 font-num font-bold text-[10px] uppercase cursor-pointer flex items-center gap-1"
                  >
                    <Trash2 className="w-3 h-3" />
                    <span>CLEAR</span>
                  </button>
                )}
              </div>
            </div>

            {/* Notifications List */}
            <div className="space-y-2">
              {state.items.length === 0 ? (
                <div className="p-6 text-center bg-[#070a12] border border-slate-800 arcade-chamfer-sm">
                  <Bell className="w-7 h-7 text-slate-600 mx-auto mb-2" />
                  <div className="font-display font-bold text-sm uppercase text-slate-300">
                    No Notifications Yet
                  </div>
                  <p className="text-[11px] font-body text-slate-500 mt-1">
                    Daily 1.5X Booster drops, Crate alerts, and Rank promotions will appear here.
                  </p>
                </div>
              ) : (
                state.items.map((item) => {
                  const style = getCategoryStyle(item.category);
                  return (
                    <div
                      key={item.id}
                      className={`p-3 arcade-chamfer-sm border flex items-start justify-between gap-3 transition-colors ${
                        item.read
                          ? 'bg-[#070a12] border-slate-800/80 opacity-80'
                          : 'bg-[#10172b] border-sky-400/50'
                      }`}
                    >
                      <div className="flex items-start gap-2.5 min-w-0">
                        <div className="w-8 h-8 arcade-chamfer-sm bg-slate-900 border border-slate-700 flex items-center justify-center shrink-0 mt-0.5">
                          {style.icon}
                        </div>
                        <div className="min-w-0">
                          <div className="flex items-center gap-1.5 flex-wrap">
                            {!item.read && (
                              <span className="w-2 h-2 rounded-full bg-amber-400 shrink-0" />
                            )}
                            <span
                              className="text-[9px] font-num font-black uppercase tracking-wider"
                              style={{ color: style.color }}
                            >
                              {style.label}
                            </span>
                            <span className="text-[9px] font-num text-slate-500">
                              · {formatRelativeTime(item.createdAt)}
                            </span>
                          </div>
                          <div className="font-display font-black text-sm uppercase tracking-wide text-white leading-snug mt-0.5">
                            {item.title}
                          </div>
                          <p className="text-[11px] font-body text-slate-300 mt-0.5 leading-snug">
                            {item.body}
                          </p>
                        </div>
                      </div>

                      {item.actionTarget && (
                        <button
                          type="button"
                          onClick={() => {
                            soundFx.playUiClick();
                            onActionClick(item, item.actionTarget);
                          }}
                          className="px-2.5 py-1.5 arcade-chamfer-sm bg-amber-400 hover:bg-amber-300 text-slate-950 font-num font-black text-[10px] uppercase shrink-0 cursor-pointer"
                        >
                          {getActionLabel(item.actionTarget)}
                        </button>
                      )}
                    </div>
                  );
                })
              )}
            </div>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
};
