import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const source = readFileSync(
    new URL("./deadline-manager.js", import.meta.url),
    "utf8"
);

const m = await import(
    "data:text/javascript;base64," +
    Buffer.from(source).toString("base64")
);

test("deadline-manager regression case 2", () => {
    assert.equal(m.classifyDeadline({dueDate:"2026-12-06"}, "2026-12-07"), "OVERDUE");
});