import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const source = readFileSync(
    new URL("./task-search.js", import.meta.url),
    "utf8"
);

const m = await import(
    "data:text/javascript;base64," +
    Buffer.from(source).toString("base64")
);

test("task-search regression case 1", () => {
    assert.deepEqual(m.searchTasks([{title:"Java"}], {query:"JAVA"}), [{title:"Java"}]);
});