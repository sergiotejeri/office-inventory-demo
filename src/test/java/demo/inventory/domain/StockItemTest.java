package demo.inventory.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockItemTest {

    @Test
    void acceptsEmptyStock() {
        var item = new StockItem("PEN-BLUE", 0);
        assertEquals("PEN-BLUE", item.sku());
        assertEquals(0, item.quantity());
    }

    @Test
    void acceptsPositiveStock() {
        assertEquals(12, new StockItem("NOTEBOOK-A4", 12).quantity());
    }

    @Test
    void rejectsNullSku() {
        assertThrows(IllegalArgumentException.class, () -> new StockItem(null, 1));
    }

    @Test
    void rejectsEmptySku() {
        assertThrows(IllegalArgumentException.class, () -> new StockItem("", 1));
    }

    @Test
    void rejectsWhitespaceOnlySku() {
        assertThrows(IllegalArgumentException.class, () -> new StockItem(" \t", 1));
    }

    @Test
    void rejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class, () -> new StockItem("PEN-BLUE", -1));
    }

    @Test
    void addsStockWithoutMutatingOriginal() {
        var original = new StockItem("PEN-BLUE", 4);
        var updated = original.add(3);
        assertEquals(new StockItem("PEN-BLUE", 7), updated);
        assertNotSame(original, updated);
        assertEquals(4, original.quantity());
    }

    @Test
    void removesStockWithoutMutatingOriginal() {
        var original = new StockItem("PEN-BLUE", 4);
        var updated = original.remove(3);
        assertEquals(new StockItem("PEN-BLUE", 1), updated);
        assertNotSame(original, updated);
        assertEquals(4, original.quantity());
    }

    @Test
    void canRemoveAllAvailableStock() {
        assertEquals(0, new StockItem("PEN-BLUE", 4).remove(4).quantity());
    }

    @Test
    void rejectsRemovingMoreThanAvailable() {
        var original = new StockItem("PEN-BLUE", 4);
        assertThrows(IllegalArgumentException.class, () -> original.remove(5));
        assertEquals(4, original.quantity());
    }

    @Test
    void rejectsAddingZeroOrNegativeAmount() {
        var item = new StockItem("PEN-BLUE", 4);
        assertThrows(IllegalArgumentException.class, () -> item.add(0));
        assertThrows(IllegalArgumentException.class, () -> item.add(-1));
    }

    @Test
    void rejectsRemovingZeroOrNegativeAmount() {
        var item = new StockItem("PEN-BLUE", 4);
        assertThrows(IllegalArgumentException.class, () -> item.remove(0));
        assertThrows(IllegalArgumentException.class, () -> item.remove(-1));
    }

    @Test
    void acceptsMaximumRepresentableStock() {
        var item = new StockItem("PEN-BLUE", Integer.MAX_VALUE - 1);
        assertEquals(Integer.MAX_VALUE, item.add(1).quantity());
    }

    @Test
    void rejectsAdditionOverflow() {
        var item = new StockItem("PEN-BLUE", Integer.MAX_VALUE);
        assertThrows(ArithmeticException.class, () -> item.add(1));
        assertEquals(Integer.MAX_VALUE, item.quantity());
    }
}
