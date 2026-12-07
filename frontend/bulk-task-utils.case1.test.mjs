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

test("bulk-task-utils regression case 1", () => {
    const s = new m.TaskSelection(); s.select(1); s.select(1); assert.equal(s.count(), 1);
});