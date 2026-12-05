package demo.inventory.reporting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StockSummaryTest {
    @Test
    void aggregatesOfficeSupplies() {
        var summary = StockSummary.summarize(Map.of("pens", 20, "paper", 4, "folders", 8), 5);
        assertEquals(32L, summary.totalQuantity());
        assertEquals(3, summary.skuCount());
        assertEquals(Set.of("paper"), summary.lowStockSkus());
        assertEquals(1, summary.lowStockCount());
    }

    @Test
    void emptyInventoryProducesZeroTotals() {
        var summary = StockSummary.summarize(Map.of(), 5);
        assertEquals(0L, summary.totalQuantity());
        assertEquals(0, summary.skuCount());
        assertEquals(0, summary.lowStockCount());
        assertTrue(summary.lowStockSkus().isEmpty());
    }

    @Test
    void thresholdIsInclusiveAndZeroQuantityCountsAsSku() {
        var summary = StockSummary.summarize(Map.of("paper", 5, "pens", 0, "clips", 6), 5);
        assertEquals(11L, summary.totalQuantity());
        assertEquals(3, summary.skuCount());
        assertEquals(List.of("paper", "pens"), List.copyOf(summary.lowStockSkus()));
        assertEquals(2, summary.lowStockCount());
    }

    @Test
    void zeroThresholdReportsOnlyOutOfStockItems() {
        var summary = StockSummary.summarize(Map.of("pens", 1, "paper", 0), 0);
        assertEquals(Set.of("paper"), summary.lowStockSkus());
    }

    @Test
    void totalDoesNotOverflowIntegerRange() {
        var summary = StockSummary.summarize(
                Map.of("paper", Integer.MAX_VALUE, "pens", Integer.MAX_VALUE), Integer.MAX_VALUE);
        assertEquals(2L * Integer.MAX_VALUE, summary.totalQuantity());
        assertEquals(2, summary.lowStockCount());
    }

    @Test
    void aggregateIsAnImmutableSnapshot() {
        var quantities = new HashMap<>(Map.of("paper", 1));
        var summary = StockSummary.summarize(quantities, 2);
        quantities.put("paper", 20);
        quantities.put("pens", 0);
        assertEquals(1L, summary.totalQuantity());
        assertEquals(1, summary.skuCount());
        assertEquals(Set.of("paper"), summary.lowStockSkus());
        assertThrows(UnsupportedOperationException.class, () -> summary.lowStockSkus().clear());
    }

    @Test
    void rejectsNullInventory() {
        assertThrows(IllegalArgumentException.class, () -> StockSummary.summarize(null, 1));
    }

    @Test
    void rejectsNegativeThreshold() {
        assertThrows(
                IllegalArgumentException.class, () -> StockSummary.summarize(Map.of(), -1));
    }

    @Test
    void rejectsNullOrBlankSkus() {
        var quantities = new HashMap<String, Integer>();
        quantities.put(null, 1);
        assertThrows(IllegalArgumentException.class, () -> StockSummary.summarize(quantities, 1));
        assertThrows(
                IllegalArgumentException.class, () -> StockSummary.summarize(Map.of(" ", 1), 1));
    }

    @Test
    void rejectsNullOrNegativeQuantities() {
        var quantities = new HashMap<String, Integer>();
        quantities.put("paper", null);
        assertThrows(IllegalArgumentException.class, () -> StockSummary.summarize(quantities, 1));
        assertThrows(
                IllegalArgumentException.class, () -> StockSummary.summarize(Map.of("paper", -1), 1));
    }
}
