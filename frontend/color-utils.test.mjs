import test from 'node:test';
import assert from 'node:assert/strict';
import { isValidHexColor, normalizeCategoryColor } from './color-utils.mjs';

test('isValidHexColor validates 3 and 6 digit hex', () => {
  assert.equal(isValidHexColor('#fff'), true);
  assert.equal(isValidHexColor('#8B5CF6'), true);
  assert.equal(isValidHexColor('red'), false);
});

test('normalizeCategoryColor returns fallback for invalid colors', () => {
  assert.equal(normalizeCategoryColor('invalid'), '#8b5cf6');
  assert.equal(normalizeCategoryColor('#ABCDEF'), '#abcdef');
});
