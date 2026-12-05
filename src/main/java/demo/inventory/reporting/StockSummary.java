package demo.inventory.reporting;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Immutable aggregate of office inventory quantities. */
public final class StockSummary {
    private final long totalQuantity;
    private final int skuCount;
    private final Set<String> lowStockSkus;

    private StockSummary(long totalQuantity, int skuCount, Set<String> lowStockSkus) {
        this.totalQuantity = totalQuantity;
        this.skuCount = skuCount;
        this.lowStockSkus = Collections.unmodifiableSet(new TreeSet<>(lowStockSkus));
    }

    /**
     * Summarizes quantities. A SKU is low in stock when its quantity is at or
     * below the nonnegative threshold. Zero quantities are included in the SKU count.
     */
    public static StockSummary summarize(Map<String, Integer> quantities, int lowStockThreshold) {
        if (quantities == null) {
            throw new IllegalArgumentException("Quantities are required");
        }
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("Threshold must be nonnegative");
        }

        long total = 0;
        Set<String> lowStock = new TreeSet<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String sku = entry.getKey();
            Integer quantity = entry.getValue();
            if (sku == null || sku.isBlank()) {
                throw new IllegalArgumentException("SKU must not be blank");
            }
            if (quantity == null || quantity < 0) {
                throw new IllegalArgumentException("Quantity must be nonnegative");
            }
            total += quantity;
            if (quantity <= lowStockThreshold) {
                lowStock.add(sku);
            }
        }
        return new StockSummary(total, quantities.size(), lowStock);
    }

    public long totalQuantity() {
        return totalQuantity;
    }

    public int skuCount() {
        return skuCount;
    }

    public Set<String> lowStockSkus() {
        return lowStockSkus;
    }

    public int lowStockCount() {
        return lowStockSkus.size();
    }
}
