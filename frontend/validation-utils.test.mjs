import test from 'node:test';
import assert from 'node:assert/strict';
import { isValidEmail, isStrongPassword } from './validation-utils.mjs';

test('isValidEmail validates format', () => {
  assert.equal(isValidEmail('student@taskflow.com'), true);
  assert.equal(isValidEmail('bad-email'), false);
});

test('isStrongPassword checks bounds', () => {
  assert.equal(isStrongPassword('secret123'), true);
  assert.equal(isStrongPassword('short'), false);
});
