import test from 'node:test';
import assert from 'node:assert/strict';
import { canAccessRoute } from './rbac-helpers.mjs';

test('canAccessRoute enforces role permissions', () => {
  assert.equal(canAccessRoute('ADMIN', 'users'), true);
  assert.equal(canAccessRoute('STUDENT', 'users'), false);
  assert.equal(canAccessRoute('TEACHER', 'assignments'), true);
});
