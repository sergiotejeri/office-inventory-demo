package demo.inventory;

import demo.inventory.application.StockRepository;
import demo.inventory.events.StockChangedCodec;
import demo.inventory.messaging.KafkaStockEventPublisher;
import demo.inventory.messaging.StockEventPublisher;
import demo.inventory.persistence.JdbcStockRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration(proxyBeanMethods = false)
public class InventoryConfiguration {
  @Bean
  StockRepository stockRepository(JdbcTemplate jdbc) {
    return new JdbcStockRepository(jdbc);
  }

  @Bean
  StockEventPublisher stockEventPublisher(KafkaTemplate<String, String> kafka) {
    return new KafkaStockEventPublisher(kafka, new StockChangedCodec());
  }
}
