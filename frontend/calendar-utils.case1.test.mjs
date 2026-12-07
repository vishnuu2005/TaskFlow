import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const source = readFileSync(
    new URL("./calendar-utils.js", import.meta.url),
    "utf8"
);

const m = await import(
    "data:text/javascript;base64," +
    Buffer.from(source).toString("base64")
);

test("calendar-utils regression case 1", () => {
    assert.equal(m.generateCalendar(2026, 11).length, 42);
});