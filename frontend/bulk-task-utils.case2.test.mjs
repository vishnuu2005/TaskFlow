import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const source = readFileSync(
    new URL("./bulk-task-utils.js", import.meta.url),
    "utf8"
);

const m = await import(
    "data:text/javascript;base64," +
    Buffer.from(source).toString("base64")
);

test("bulk-task-utils regression case 2", () => {
    assert.throws(() => m.buildPriorityUpdates([], "INVALID"));
});