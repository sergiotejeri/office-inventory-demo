package demo.inventory.events;

import java.time.Instant;
import java.util.Objects;

/** A notification that an office supply has a new, non-negative stock level. */
public record StockChanged(String sku, int quantity, Instant occurredAt) {
    public StockChanged {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity must not be negative");
        }
        Objects.requireNonNull(occurredAt, "Event timestamp is required");
    }
}
