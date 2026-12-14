package propertyinsurance;

import java.util.Map;

/** Перетворює предметні й контракні результати на HTTP-відповіді. */
public final class PropertyView {
    public record HttpResponse(int status, Object body) {
    }

    public HttpResponse from(PropertyController.Result result) {
        return switch (result.kind()) {
            case SUCCESS -> new HttpResponse(200, result.records());
            case INVALID -> new HttpResponse(400,
                    Map.of("error", result.message()));
            case DUPLICATE -> new HttpResponse(409,
                    Map.of("error", result.message()));
            case NOT_FOUND -> new HttpResponse(404,
                    Map.of("error", result.message()));
            case CREATED -> new HttpResponse(201, result.record());
            case UPDATED -> new HttpResponse(200, result.record());
            case DELETED -> new HttpResponse(204, null);
            case STORAGE_ERROR -> new HttpResponse(500,
                    Map.of("error", result.message()));
        };
    }
}
