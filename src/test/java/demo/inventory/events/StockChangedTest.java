package demo.inventory.events;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class StockChangedTest {
    private static final Instant TIME = Instant.parse("2026-01-01T09:30:00.123456789Z");
    private final StockChangedCodec codec = new StockChangedCodec();

    @Test
    void roundTripRetainsSkuQuantityAndTimestampPrecision() throws Exception {
        var event = new StockChanged("PAPER-A4", 25, TIME);
        assertEquals(event, codec.decode(codec.encode(event)));
    }

    @Test
    void jsonUsesStableFieldNamesAndTypes() throws Exception {
        var json = new ObjectMapper().readTree(codec.encode(new StockChanged("PEN-BLUE", 0, TIME)));
        assertEquals(3, json.size());
        assertEquals("PEN-BLUE", json.get("sku").asText());
        assertTrue(json.get("quantity").isIntegralNumber());
        assertEquals(0, json.get("quantity").asInt());
        assertEquals(TIME.toString(), json.get("occurredAt").asText());
    }

    @Test
    void deserializesIndependentFixture() throws Exception {
        var json = """
                {"occurredAt":"2026-01-01T09:30:00.123456789Z","quantity":7,"sku":"NOTEBOOK"}
                """;
        assertEquals(new StockChanged("NOTEBOOK", 7, TIME), codec.decode(json));
    }

    @Test
    void rejectsBlankOrNullSku() {
        assertThrows(IllegalArgumentException.class, () -> new StockChanged(" ", 1, TIME));
        assertThrows(IllegalArgumentException.class, () -> new StockChanged(null, 1, TIME));
    }

    @Test
    void rejectsNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new StockChanged("PEN", -1, TIME));
    }

    @Test
    void rejectsMissingTime() {
        assertThrows(NullPointerException.class, () -> new StockChanged("PEN", 1, null));
    }

    @Test
    void rejectsIncompleteOrInvalidJson() {
        assertThrows(JsonProcessingException.class, () -> codec.decode("{"));
        assertThrows(JsonProcessingException.class, () -> codec.decode("""
                {"sku":"PEN","occurredAt":"2026-01-01T09:30:00Z"}
                """));
        assertThrows(JsonProcessingException.class, () -> codec.decode("""
                {"sku":"PEN","occurredAt":"2026-01-01T09:30:00Z","quantity":null}
                """));
        assertThrows(JsonProcessingException.class, () -> codec.decode("""
                {"sku":"PEN","occurredAt":"2026-01-01T09:30:00Z","quantity":-1}
                """));
    }

    @Test
    void rejectsNullEvent() {
        assertThrows(NullPointerException.class, () -> codec.encode(null));
        assertThrows(NullPointerException.class, () -> codec.decode("null"));
    }
}
