package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.inject.Guice;
import com.google.inject.Injector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PropertyWebServerTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void servesPageAndPropertyCrudThroughHttp() throws Exception {
        Injector injector = Guice.createInjector(
                new PersistenceModule(temporaryDirectory.resolve("web.db")),
                new WebServerModule());
        WebServer server = injector.getInstance(WebServer.class);
        server.start();
        HttpClient client = HttpClient.newHttpClient();
        try {
            HttpResponse<String> root = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:8080/")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, root.statusCode());
            assertTrue(root.body().contains("Страхування майна"));

            HttpResponse<String> list = client.send(
                    HttpRequest.newBuilder(
                            URI.create("http://localhost:8080/api/propertyinsurance")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, list.statusCode());
            assertEquals("[]", list.body());

            HttpResponse<String> created = client.send(
                    HttpRequest.newBuilder(
                            URI.create("http://localhost:8080/api/propertyinsurance"))
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "{\"id\":\"P-1\",\"description\":\"Квартира\",\"declaredValue\":1000}"))
                            .header("Content-Type", "application/json").build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(201, created.statusCode());

            HttpResponse<String> duplicate = client.send(
                    HttpRequest.newBuilder(
                            URI.create("http://localhost:8080/api/propertyinsurance"))
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "{\"id\":\"P-1\",\"description\":\"Інший\",\"declaredValue\":2000}"))
                            .header("Content-Type", "application/json").build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(409, duplicate.statusCode());

            HttpResponse<String> updated = client.send(
                    HttpRequest.newBuilder(
                            URI.create("http://localhost:8080/api/propertyinsurance/P-1"))
                            .PUT(HttpRequest.BodyPublishers.ofString(
                                    "{\"description\":\"Новий опис\",\"declaredValue\":1500}"))
                            .header("Content-Type", "application/json").build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, updated.statusCode());

            HttpResponse<String> deleted = client.send(
                    HttpRequest.newBuilder(
                            URI.create("http://localhost:8080/api/propertyinsurance/P-1"))
                            .DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(204, deleted.statusCode());

            HttpResponse<String> missing = client.send(
                    HttpRequest.newBuilder(
                            URI.create("http://localhost:8080/api/propertyinsurance/P-1"))
                            .DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(404, missing.statusCode());
        } finally {
            server.stop();
        }
    }
}
