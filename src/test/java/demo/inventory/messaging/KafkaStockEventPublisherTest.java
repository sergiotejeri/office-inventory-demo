package demo.inventory.messaging;

import static org.junit.jupiter.api.Assertions.*;

import demo.inventory.events.StockChanged;
import demo.inventory.events.StockChangedCodec;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

class KafkaStockEventPublisherTest {
    private final StockChanged event =
            new StockChanged("NOTEBOOK-A5", 20, Instant.parse("2026-01-01T10:00:00Z"));
    private final StockChangedCodec codec = new StockChangedCodec();
    private final FakeKafkaTemplate kafka = new FakeKafkaTemplate();

    @Test
    void publishesExactEventOnOfficeTopicWithSkuKey() throws Exception {
        var publisher = new KafkaStockEventPublisher(kafka, codec);
        publisher.publish(event).join();

        assertEquals(1, kafka.sendCount);
        assertEquals("office-stock-changed", kafka.topic);
        assertEquals(event.sku(), kafka.key);
        assertEquals(event, codec.decode(kafka.payload));
    }

    @Test
    void completesOnlyAfterKafkaSendCompletes() {
        kafka.result = new CompletableFuture<>();
        var published = new KafkaStockEventPublisher(kafka, codec).publish(event);
        assertFalse(published.isDone());
        kafka.result.complete(null);
        assertNull(published.join());
    }

    @Test
    void reportsAsyncSendFailure() {
        var cause = new IllegalStateException("Kafka unavailable");
        kafka.result = CompletableFuture.failedFuture(cause);
        var published = new KafkaStockEventPublisher(kafka, codec).publish(event);
        assertSame(cause, assertThrows(CompletionException.class, published::join).getCause());
    }

    @Test
    void reportsImmediateSendFailure() {
        var cause = new IllegalStateException("Kafka unavailable");
        kafka.failure = cause;
        var published = new KafkaStockEventPublisher(kafka, codec).publish(event);
        assertSame(cause, assertThrows(CompletionException.class, published::join).getCause());
    }

    @Test
    void rejectsNullEventBeforeSending() {
        var publisher = new KafkaStockEventPublisher(kafka, codec);
        assertThrows(NullPointerException.class, () -> publisher.publish(null));
        assertEquals(0, kafka.sendCount);
    }

    @Test
    void requiresItsDependencies() {
        assertThrows(NullPointerException.class, () -> new KafkaStockEventPublisher(null, codec));
        assertThrows(NullPointerException.class, () -> new KafkaStockEventPublisher(kafka, null));
    }

    private static final class FakeKafkaTemplate extends KafkaTemplate<String, String> {
        private int sendCount;
        private String topic;
        private String key;
        private String payload;
        private RuntimeException failure;
        private CompletableFuture<SendResult<String, String>> result =
                CompletableFuture.completedFuture(null);

        private FakeKafkaTemplate() {
            super(new DefaultKafkaProducerFactory<>(Map.of()));
        }

        @Override
        public CompletableFuture<SendResult<String, String>> send(
                String topic, String key, String payload) {
            this.sendCount++;
            this.topic = topic;
            this.key = key;
            this.payload = payload;
            if (failure != null) {
                throw failure;
            }
            return result;
        }
    }
}
