package demo.inventory.web;

import demo.inventory.application.StockService;
import demo.inventory.domain.StockItem;
import demo.inventory.events.StockChanged;
import demo.inventory.messaging.StockEventPublisher;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Explicit snapshot publication for the office stationery demo.
 * Acknowledgement does not imply delivery to or processing by consumers.
 * This operation is not coupled transactionally to a stock update.
 */
@RestController
@RequestMapping("/stock")
public class StockPublicationController {
    private final StockService stock;
    private final StockEventPublisher publisher;
    private final Clock clock;
    private final Duration timeout;

    @Autowired
    public StockPublicationController(StockService stock, StockEventPublisher publisher) {
        this(stock, publisher, Clock.systemUTC(), Duration.ofSeconds(2));
    }

    StockPublicationController(
            StockService stock, StockEventPublisher publisher, Clock clock, Duration timeout) {
        this.stock = stock;
        this.publisher = publisher;
        this.clock = clock;
        this.timeout = timeout;
    }

    @PostMapping("/{sku}/publish")
    public ResponseEntity<Void> publish(@PathVariable("sku") String sku) {
        StockItem item = stock.read(sku);
        var event = new StockChanged(item.sku(), item.quantity(), clock.instant());
        try {
            publisher.publish(event).get(timeout.toMillis(), TimeUnit.MILLISECONDS);
            return ResponseEntity.noContent().build();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return unavailable();
        } catch (ExecutionException | TimeoutException | RuntimeException exception) {
            return unavailable();
        }
    }

    @ExceptionHandler(StockService.StockItemNotFoundException.class)
    public ResponseEntity<StockController.ApiError> notFound(
            StockService.StockItemNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new StockController.ApiError(exception.getMessage()));
    }

    private static ResponseEntity<Void> unavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}
