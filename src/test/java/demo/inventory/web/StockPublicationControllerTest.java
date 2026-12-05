package demo.inventory.web;

import demo.inventory.application.StockRepository;
import demo.inventory.application.StockService;
import demo.inventory.domain.StockItem;
import demo.inventory.events.StockChanged;
import demo.inventory.messaging.StockEventPublisher;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockPublicationControllerTest {
    private static final Instant TIME = Instant.parse("2026-01-02T03:04:05Z");
    private final Clock clock = Clock.fixed(TIME, ZoneOffset.UTC);
    private final Map<String, StockItem> items = new HashMap<>();
    private final StockService stock = new StockService(new StockRepository() {
        @Override
        public Optional<StockItem> find(String sku) {
            return Optional.ofNullable(items.get(sku));
        }

        @Override
        public void save(StockItem item) {
            items.put(item.sku(), item);
        }
    });

    @Test
    void acknowledgedSnapshotReturnsNoContentAndRepresentsCurrentStock() throws Exception {
        var published = new AtomicReference<StockChanged>();
        stock.create("PENCIL-BOX", 4);
        stock.add("PENCIL-BOX", 2);
        var mvc = mvc(event -> {
            published.set(event);
            return CompletableFuture.completedFuture(null);
        });
        mvc.perform(post("/stock/PENCIL-BOX/publish"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        assertEquals(new StockChanged("PENCIL-BOX", 6, TIME), published.get());
        assertEquals(6, stock.read("PENCIL-BOX").quantity());
    }

    @Test
    void missingStockDoesNotPublish() throws Exception {
        mvc(event -> {
            fail("Missing stock must not be published");
            return CompletableFuture.completedFuture(null);
        }).perform(post("/stock/MISSING/publish"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Stock item not found"));
    }

    @Test
    void failedAcknowledgementReturnsUnavailableWithoutChangingStock() throws Exception {
        stock.create("PENCIL-BOX", 4);
        mvc(event -> CompletableFuture.failedFuture(new IllegalStateException("Broker unavailable")))
                .perform(post("/stock/PENCIL-BOX/publish"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string(""));
        assertEquals(4, stock.read("PENCIL-BOX").quantity());
    }

    @Test
    void publicationExceptionReturnsUnavailable() throws Exception {
        stock.create("PENCIL-BOX", 4);
        mvc(event -> {
            throw new IllegalStateException("Broker unavailable");
        }).perform(post("/stock/PENCIL-BOX/publish"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void missingAcknowledgementTimesOutWithoutChangingStock() throws Exception {
        stock.create("PENCIL-BOX", 4);
        mvc(event -> new CompletableFuture<>())
                .perform(post("/stock/PENCIL-BOX/publish"))
                .andExpect(status().isServiceUnavailable());
        assertEquals(4, stock.read("PENCIL-BOX").quantity());
    }

    @Test
    void interruptionPreservesInterruptStatus() {
        stock.create("PENCIL-BOX", 4);
        var controller = new StockPublicationController(stock, event -> new CompletableFuture<>(),
                clock, Duration.ofMillis(10));
        try {
            Thread.currentThread().interrupt();
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
                    controller.publish("PENCIL-BOX").getStatusCode());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void publicConstructorPublishesExplicitSnapshot() {
        stock.create("NOTEBOOK-A4", 0);
        var controller = new StockPublicationController(stock,
                event -> CompletableFuture.completedFuture(null));
        assertEquals(HttpStatus.NO_CONTENT, controller.publish("NOTEBOOK-A4").getStatusCode());
    }

    private MockMvc mvc(StockEventPublisher publisher) {
        var controller = new StockPublicationController(stock, publisher, clock, Duration.ofMillis(10));
        return MockMvcBuilders.standaloneSetup(controller).build();
    }
}
