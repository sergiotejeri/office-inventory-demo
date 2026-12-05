package demo.inventory.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import demo.inventory.events.StockChanged;
import demo.inventory.events.StockChangedCodec;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import org.springframework.kafka.core.KafkaTemplate;

/** Spring Kafka adapter; the SKU is the key for office stock notifications. */
public final class KafkaStockEventPublisher implements StockEventPublisher {
    public static final String TOPIC = "office-stock-changed";

    private final KafkaTemplate<String, String> kafka;
    private final StockChangedCodec codec;

    public KafkaStockEventPublisher(KafkaTemplate<String, String> kafka, StockChangedCodec codec) {
        this.kafka = Objects.requireNonNull(kafka, "Kafka template is required");
        this.codec = Objects.requireNonNull(codec, "Stock event codec is required");
    }

    @Override
    public CompletableFuture<Void> publish(StockChanged event) {
        Objects.requireNonNull(event, "Stock event is required");
        try {
            return kafka.send(TOPIC, event.sku(), codec.encode(event)).thenApply(result -> null);
        } catch (JsonProcessingException | RuntimeException exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }
}
