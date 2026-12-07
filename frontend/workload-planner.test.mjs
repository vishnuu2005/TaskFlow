import test from "node:test";
import assert from "node:assert/strict";
import * as m from "./workload-planner.mjs";

test("calculates daily completion", () => {
    const tasks = [
        {dueDate:"2026-12-07", completed:true},
        {dueDate:"2026-12-07", completed:false},
        {dueDate:"2026-12-08", completed:true}
    ];

    assert.deepEqual(
        m.dailyCompletion(tasks, "2026-12-07"),
        {total:2, completed:1, pending:1, rate:50}
    );

    assert.equal(m.dailyCompletion([], "2026-12-07").rate, 0);
});
