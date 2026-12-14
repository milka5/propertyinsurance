import { mkdirSync, writeFileSync } from "node:fs";
import { dirname, resolve } from "node:path";
import type { PropertyRecord } from "./PropertyRecord";

export class HtmlPropertyPageGenerator {
  generate(properties: PropertyRecord[], outputPath: string): void {
    const rows = properties.length === 0
      ? '      <tr><td colspan="3">Немає даних для відображення.</td></tr>\n'
      : properties.map((property) =>
        `      <tr><td>${property.id}</td><td>${property.description}</td><td>${property.declaredValue.toString()}</td></tr>\n`
      ).join("");
    const html = `<!doctype html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <title>Збережене майно</title>
</head>
<body>
  <table>
    <thead>
      <tr><th>Ідентифікатор</th><th>Опис</th><th>Оголошена вартість</th></tr>
    </thead>
    <tbody>
${rows}    </tbody>
  </table>
</body>
</html>
`;
    const absolutePath = resolve(outputPath);
    mkdirSync(dirname(absolutePath), { recursive: true });
    writeFileSync(absolutePath, html, "utf8");
  }
}
