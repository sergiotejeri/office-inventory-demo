import java.time.Duration;
import java.util.*;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import com.fasterxml.jackson.databind.ObjectMapper;

class VerifyKafka {
    public static void main(String[] args) throws Exception {
        var props = new Properties();
        props.put("bootstrap.servers", "127.0.0.1:19095");
        props.put("group.id", "office-demo-verification-" + UUID.randomUUID());
        props.put("auto.offset.reset", "earliest");
        props.put("enable.auto.commit", "false");
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        var mapper = new ObjectMapper();
        try (var consumer = new KafkaConsumer<String,String>(props)) {
          consumer.subscribe(List.of("office-stock-changed"));
          long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
          while (System.nanoTime() < deadline) {
            for (var record : consumer.poll(Duration.ofMillis(500))) {
              if (args[0].equals(record.key())) {
                var json = mapper.readTree(record.value());
                if (!args[0].equals(json.path("sku").asText()) || json.path("quantity").asInt() != 14 || json.path("occurredAt").asText().isBlank()) {
                    throw new AssertionError("Unexpected stock event");
                }
                System.out.println("VERIFIED_EVENT=" + record.value());
                return;
              }
            }
          }
          throw new AssertionError("Expected office stock event not received");
        }
    }
}
