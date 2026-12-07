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

test("deadline-manager regression case 1", () => {
    assert.equal(m.daysUntilDeadline("2026-12-10","2026-12-07"), 3);
});