package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HtmlPropertyPageGeneratorTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void writesRawDescriptionAndFullDoublePrecision() throws Exception {
        Path page = temporaryDirectory.resolve("propertyinsurance.html");
        String description = "<будинок> & \"сад\"";

        new HtmlPropertyPageGenerator().generate(
                List.of(new PropertyRecord(
                        "PROP-001", description, 0.30000000000000004)),
                page);

        String html = Files.readString(page);
        assertTrue(html.contains("<th>Ідентифікатор</th>"));
        assertTrue(html.contains("<th>Опис</th>"));
        assertTrue(html.contains("<th>Оголошена вартість</th>"));
        assertTrue(html.contains("<td>" + description + "</td>"));
        assertTrue(html.contains("<td>0.30000000000000004</td>"));
        assertTrue(!html.contains("&lt;будинок&gt;"));
    }

    @Test
    void rendersHeadersAndUkrainianEmptyState() throws Exception {
        Path page = temporaryDirectory.resolve("empty.html");

        new HtmlPropertyPageGenerator().generate(List.of(), page);

        String html = Files.readString(page);
        assertTrue(html.contains("<th>Ідентифікатор</th>"));
        assertTrue(html.contains("<th>Опис</th>"));
        assertTrue(html.contains("<th>Оголошена вартість</th>"));
        assertTrue(html.contains("Немає даних для відображення."));
    }
}
