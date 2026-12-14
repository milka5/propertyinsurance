import { mkdtempSync, readFileSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { afterEach, describe, expect, it } from "vitest";
import { HtmlPropertyPageGenerator } from "../src/HtmlPropertyPageGenerator";

describe("HtmlPropertyPageGenerator", () => {
  let directory: string;

  afterEach(() => {
    if (directory) {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  it("keeps the existing raw description and numeric formatting behavior", () => {
    directory = mkdtempSync(join(tmpdir(), "propertyinsurance-"));
    const output = join(directory, "propertyinsurance.html");
    new HtmlPropertyPageGenerator().generate([
      { id: "PROP-001", description: '<будинок> & "сад"', declaredValue: 0.30000000000000004 }
    ], output);
    const html = readFileSync(output, "utf8");
    expect(html).toContain("<td><будинок> & \"сад\"</td>");
    expect(html).toContain("<td>0.30000000000000004</td>");
    expect(html).not.toContain("&lt;будинок&gt;");
  });
});
