package demo.inventory.application;

import demo.inventory.domain.StockItem;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StockServiceTest {
    private final MemoryRepository repository = new MemoryRepository();
    private final StockService service = new StockService(repository);

    @Test
    void createsAndReadsStationeryStock() {
        var item = service.create("PEN-BOX", 4);
        assertEquals(new StockItem("PEN-BOX", 4), item);
        assertEquals(item, service.read("PEN-BOX"));
        assertEquals(1, repository.saves);
    }

    @Test
    void duplicateDoesNotOverwriteExistingStock() {
        service.create("PEN-BOX", 4);
        assertThrows(StockService.DuplicateStockItemException.class,
                () -> service.create("PEN-BOX", 20));
        assertEquals(4, service.read("PEN-BOX").quantity());
        assertEquals(1, repository.saves);
    }

    @Test
    void invalidCreateDoesNotSave() {
        assertThrows(IllegalArgumentException.class, () -> service.create("PEN-BOX", -1));
        assertEquals(0, repository.saves);
    }

    @Test
    void missingSkuIsRejectedForReadAndChanges() {
        assertThrows(StockService.StockItemNotFoundException.class, () -> service.read("MISSING"));
        assertThrows(StockService.StockItemNotFoundException.class, () -> service.add("MISSING", 1));
        assertThrows(StockService.StockItemNotFoundException.class, () -> service.remove("MISSING", 1));
        assertEquals(0, repository.saves);
    }

    @Test
    void changesPersistAndKeepOtherItemsUnchanged() {
        service.create("PEN-BOX", 4);
        service.create("NOTEBOOK", 10);
        assertEquals(7, service.add("PEN-BOX", 3).quantity());
        assertEquals(2, service.remove("PEN-BOX", 5).quantity());
        assertEquals(2, service.read("PEN-BOX").quantity());
        assertEquals(10, service.read("NOTEBOOK").quantity());
        assertEquals(4, repository.saves);
    }

    @Test
    void rejectedChangesLeaveStockAndSaveCountUnchanged() {
        service.create("PEN-BOX", 4);
        assertThrows(IllegalArgumentException.class, () -> service.remove("PEN-BOX", 5));
        assertThrows(IllegalArgumentException.class, () -> service.add("PEN-BOX", 0));
        assertThrows(ArithmeticException.class, () -> service.add("PEN-BOX", Integer.MAX_VALUE));
        assertEquals(4, service.read("PEN-BOX").quantity());
        assertEquals(1, repository.saves);
    }

    private static class MemoryRepository implements StockRepository {
        final Map<String, StockItem> items = new HashMap<>();
        int saves;
        public Optional<StockItem> find(String sku) {
            return Optional.ofNullable(items.get(sku));
        }
        public void save(StockItem item) {
            items.put(item.sku(), item);
            saves++;
        }
    }
}
