import test from 'node:test';
import assert from 'node:assert/strict';
import { countUnread, formatBadgeCount } from './notification-utils.mjs';

test('countUnread counts unread notifications', () => {
  assert.equal(countUnread([{ read: false }, { read: true }, { isRead: false }]), 2);
});

test('formatBadgeCount caps at 99+', () => {
  assert.equal(formatBadgeCount(0), '');
  assert.equal(formatBadgeCount(5), '5');
  assert.equal(formatBadgeCount(120), '99+');
});
