import test from 'node:test';
import assert from 'node:assert/strict';
import { paginate } from './pagination-utils.mjs';

test('paginate slices items and clamps page bounds', () => {
  const res = paginate([1, 2, 3, 4, 5], 2, 2);
  assert.deepEqual(res.items, [3, 4]);
  assert.equal(res.totalPages, 3);
  assert.equal(paginate([1, 2], 99, 2).currentPage, 1);
});
