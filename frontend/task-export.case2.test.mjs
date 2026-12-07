import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const source = readFileSync(
    new URL("./task-export.js", import.meta.url),
    "utf8"
);

const m = await import(
    "data:text/javascript;base64," +
    Buffer.from(source).toString("base64")
);

test("task-export regression case 2", () => {
    assert.ok(m.generateTaskCsv([{title:"=1+1"}]).includes(String.fromCharCode(39)+"=1+1"));
});