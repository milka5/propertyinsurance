package propertyinsurance;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** Формує статичну HTML-сторінку зі збереженим майном. */
public final class HtmlPropertyPageGenerator {
    public void generate(List<PropertyRecord> properties, Path outputPath)
            throws IOException {
        Objects.requireNonNull(properties);
        Objects.requireNonNull(outputPath);

        StringBuilder html = new StringBuilder("""
                <!doctype html>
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
                """);

        if (properties.isEmpty()) {
            html.append("""
                      <tr><td colspan="3">Немає даних для відображення.</td></tr>
                    """);
        } else {
            for (PropertyRecord property : properties) {
                html.append("      <tr><td>")
                        .append(property.id())
                        .append("</td><td>")
                        .append(property.description())
                        .append("</td><td>")
                        .append(Double.toString(property.declaredValue()))
                        .append("</td></tr>\n");
            }
        }

        html.append("""
                    </tbody>
                  </table>
                </body>
                </html>
                """);

        Path absoluteOutputPath = outputPath.toAbsolutePath().normalize();
        Files.createDirectories(absoluteOutputPath.getParent());
        Files.writeString(
                absoluteOutputPath, html.toString(), StandardCharsets.UTF_8);
    }
}
