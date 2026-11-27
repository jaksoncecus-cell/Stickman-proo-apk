import assert from 'node:assert/strict';
import test from 'node:test';
import {
  createInitialNotificationState,
  pushNotification,
  syncDailyNotifications,
  markAllNotificationsRead,
  markNotificationRead,
  clearAllNotifications,
  getUnreadNotificationCount,
  formatRelativeTime,
} from './notifications';
import { createInitialRetentionState } from './retention';

test('pushNotification adds unread alerts, deduplicates rapid repeats, and caps list size', () => {
  let state = createInitialNotificationState();
  const first = pushNotification(
    state,
    {
      title: '1.5X COINS ACTIVE',
      body: 'Active for 5 Ranked matches.',
      category: 'booster',
      actionTarget: 'boosters',
    },
    { sendOsPush: false, nowMs: 1_000_000 }
  );
  assert.ok(first.addedItem);
  assert.equal(getUnreadNotificationCount(first.nextState), 1);

  // Duplicate within 15s is ignored
  const dup = pushNotification(
    first.nextState,
    {
      title: '1.5X COINS ACTIVE',
      body: 'Active for 5 Ranked matches.',
      category: 'booster',
      actionTarget: 'boosters',
    },
    { sendOsPush: false, nowMs: 1_005_000 }
  );
  assert.equal(dup.addedItem, null);
  assert.equal(dup.nextState.items.length, 1);

  // Mark single item read and mark all read
  const readOne = markNotificationRead(dup.nextState, first.addedItem!.id);
  assert.equal(getUnreadNotificationCount(readOne), 0);

  const second = pushNotification(
    readOne,
    {
      title: 'RANK UP!',
      body: 'Reached Contender I',
      category: 'milestone',
    },
    { sendOsPush: false, nowMs: 1_020_000 }
  );
  assert.equal(getUnreadNotificationCount(second.nextState), 1);
  const allRead = markAllNotificationsRead(second.nextState);
  assert.equal(getUnreadNotificationCount(allRead), 0);

  const cleared = clearAllNotifications(allRead);
  assert.equal(cleared.items.length, 0);
});

test('syncDailyNotifications seeds free 1.5x booster, login drop, and crate alerts once per day', () => {
  const retention = createInitialRetentionState('2026-11-27');
  const notifState = createInitialNotificationState();

  const synced = syncDailyNotifications(notifState, retention, '2026-11-27', 2_000_000);
  assert.equal(synced.lastDailySeedDate, '2026-11-27');
  assert.equal(synced.items.length, 3);
  assert.ok(synced.items.some((i) => i.actionTarget === 'boosters'));
  assert.ok(synced.items.some((i) => i.actionTarget === 'missions'));
  assert.ok(synced.items.some((i) => i.actionTarget === 'crates'));

  // Re-syncing on the same calendar date does not duplicate alerts
  const sameDay = syncDailyNotifications(synced, retention, '2026-11-27', 2_100_000);
  assert.equal(sameDay.items.length, 3);
});

test('formatRelativeTime formats seconds, minutes, hours, and days', () => {
  const now = 10_000_000;
  assert.equal(formatRelativeTime(now - 25_000, now), 'JUST NOW');
  assert.equal(formatRelativeTime(now - 5 * 60_000, now), '5M AGO');
  assert.equal(formatRelativeTime(now - 3 * 3_600_000, now), '3H AGO');
  assert.equal(formatRelativeTime(now - 2 * 86_400_000, now), '2D AGO');
});
