package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class PropertyViewTest {
    private final PropertyView view = new PropertyView();

    @Test
    void mapsSuccessAndContractErrorsToHttpResponses() {
        assertEquals(200, view.from(PropertyController.Result.success(List.of())).status());
        assertEquals(201, view.from(PropertyController.Result.created(
                new PropertyRecord("P-1", "Опис", 100))).status());
        assertEquals(200, view.from(PropertyController.Result.updated(
                new PropertyRecord("P-1", "Опис", 100))).status());
        assertEquals(204, view.from(PropertyController.Result.deleted()).status());
        assertEquals(400, view.from(PropertyController.Result.invalid()).status());
        assertEquals(409, view.from(PropertyController.Result.duplicate()).status());
        assertEquals(404, view.from(PropertyController.Result.notFound()).status());
        assertEquals(500, view.from(PropertyController.Result.storageError()).status());
        assertNotNull(view.from(PropertyController.Result.storageError()).body());
    }
}
