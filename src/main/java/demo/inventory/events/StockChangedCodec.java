package demo.inventory.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.Objects;

/** JSON wire format for office stock notifications. Timestamps use ISO-8601. */
public final class StockChangedCodec {
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);

    public String encode(StockChanged event) throws JsonProcessingException {
        return mapper.writeValueAsString(Objects.requireNonNull(event, "Event is required"));
    }

    public StockChanged decode(String json) throws JsonProcessingException {
        return Objects.requireNonNull(
                mapper.readValue(json, StockChanged.class), "Event is required");
    }
}
