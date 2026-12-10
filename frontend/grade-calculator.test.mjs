import test from 'node:test';
import assert from 'node:assert/strict';
import { calculatePercentage, toLetterGrade } from './grade-calculator.mjs';

test('calculatePercentage handles zero total safely', () => {
  assert.equal(calculatePercentage(45, 50), 90);
  assert.equal(calculatePercentage(10, 0), 0);
});

test('toLetterGrade maps ranges accurately', () => {
  assert.equal(toLetterGrade(92), 'A');
  assert.equal(toLetterGrade(75), 'C');
  assert.equal(toLetterGrade(50), 'F');
});
