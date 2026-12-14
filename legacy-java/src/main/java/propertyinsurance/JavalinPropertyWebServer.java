package propertyinsurance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import java.util.Objects;
import java.util.List;

/** Єдина точка Javalin-залежності: маршрути, JSON і статичні ресурси. */
public final class JavalinPropertyWebServer implements WebServer {
    private final PropertyController controller;
    private final PropertyView view;
    private Javalin javalin;

    @Inject
    public JavalinPropertyWebServer(PropertyController controller, PropertyView view) {
        this.controller = Objects.requireNonNull(controller);
        this.view = Objects.requireNonNull(view);
    }

    @Override
    public void start() {
        javalin = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
        });

        javalin.get("/api/propertyinsurance", ctx ->
                send(ctx, view.from(controller.findAll())));
        javalin.post("/api/propertyinsurance", ctx -> {
            JsonNode body = new ObjectMapper().readTree(ctx.body());
            String id = text(body, "id");
            String description = text(body, "description");
            double declaredValue = decimal(body, "declaredValue");
            Property property = new Property(new PropertyPersistenceProxy(
                    controller));
            property.initialize(id, description, declaredValue);
            send(ctx, view.from(controller.create(property)));
        });
        javalin.put("/api/propertyinsurance/{id}", ctx ->
                update(ctx));
        javalin.patch("/api/propertyinsurance/{id}", ctx ->
                update(ctx));
        javalin.delete("/api/propertyinsurance/{id}", ctx ->
                send(ctx, view.from(controller.delete(ctx.pathParam("id")))));

        javalin.start(8080);
    }

    private void update(io.javalin.http.Context ctx) throws Exception {
        JsonNode body = new ObjectMapper().readTree(ctx.body());
        String description = text(body, "description");
        double declaredValue = decimal(body, "declaredValue");
        send(ctx, view.from(controller.update(
                ctx.pathParam("id"), description, declaredValue)));
    }

    private static void send(io.javalin.http.Context ctx,
                             PropertyView.HttpResponse response) {
        ctx.status(response.status());
        if (response.body() != null) {
            ctx.json(response.body());
        }
    }

    private static String text(JsonNode body, String field) {
        if (body == null || !body.has(field) || body.get(field).isNull()) {
            return null;
        }
        return body.get(field).asText();
    }

    private static double decimal(JsonNode body, String field) {
        if (body == null || !body.has(field) || body.get(field).isNull()) {
            return Double.NaN;
        }
        return body.get(field).isNumber()
                ? body.get(field).doubleValue()
                : Double.NaN;
    }

    @Override
    public void stop() {
        if (javalin != null) {
            javalin.stop();
        }
    }

    private static final class PropertyPersistenceProxy implements PropertyPersistence {
        private final PropertyController controller;

        private PropertyPersistenceProxy(PropertyController controller) {
            this.controller = controller;
        }

        @Override
        public void save(Property property) {
        }

        @Override
        public List<PropertyRecord> findAll() {
            return java.util.List.of();
        }

        @Override
        public CreateResult create(Property property) {
            return CreateResult.STORAGE_ERROR;
        }

        @Override
        public UpdateResult update(String id, String description, double declaredValue) {
            return UpdateResult.STORAGE_ERROR;
        }

        @Override
        public DeleteResult delete(String id) {
            return DeleteResult.STORAGE_ERROR;
        }
    }
}
