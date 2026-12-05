package demo.inventory.messaging;

import demo.inventory.events.StockChanged;
import java.util.concurrent.CompletableFuture;

/** Publishes office supply stock notifications. Completion means broker acknowledgement. */
public interface StockEventPublisher {
    CompletableFuture<Void> publish(StockChanged event);
}
