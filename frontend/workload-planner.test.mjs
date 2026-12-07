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

test("filters inclusive date ranges", () => {
    const tasks = [
        {id:1, dueDate:"2026-12-07"},
        {id:2, dueDate:"2026-12-09"},
        {id:3, dueDate:"2026-12-12"},
        {id:4}
    ];

    assert.deepEqual(
        m.tasksInRange(tasks, "2026-12-07", "2026-12-09")
            .map(t => t.id),
        [1,2]
    );

    assert.throws(() =>
        m.tasksInRange(tasks, "2026-12-10", "2026-12-01")
    );
});

test("detects overloaded dates", () => {
    const tasks = Array.from({length:7}, () => ({
        dueDate:"2026-12-07",
        completed:false
    }));

    assert.deepEqual(m.overloadedDays(tasks, 5), [
        {date:"2026-12-07", count:7, excess:2}
    ]);

    assert.deepEqual(m.overloadedDays([], 5), []);
    assert.throws(() => m.overloadedDays(tasks, 0));
});

test("estimates pending task effort", () => {
    const tasks = [
        {dueDate:"2026-12-07", priority:"HIGH"},
        {dueDate:"2026-12-07", estimatedMinutes:30},
        {dueDate:"2026-12-07", completed:true}
    ];

    assert.deepEqual(
        m.estimateDailyEffort(tasks, "2026-12-07"),
        {tasks:2, minutes:120, hours:2}
    );
});

test("generates schedule across year boundary", () => {
    const schedule = m.weeklySchedule([
        {dueDate:"2027-01-01", priority:"LOW"}
    ], "2026-12-29");

    assert.equal(schedule.length, 7);
    assert.equal(schedule[0].date, "2026-12-29");
    assert.equal(schedule[6].date, "2027-01-04");
    assert.equal(schedule[3].tasks.length, 1);
    assert.equal(schedule[3].effort.minutes, 30);

    assert.throws(() =>
        m.weeklySchedule([], "2026-02-30")
    );
});
