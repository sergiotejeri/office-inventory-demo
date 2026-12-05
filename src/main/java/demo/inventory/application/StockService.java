package demo.inventory.application;

import demo.inventory.domain.StockItem;
import org.springframework.stereotype.Service;

/** Use cases for the single-instance office inventory demo. */
@Service
public class StockService {
    private final StockRepository repository;

    public StockService(StockRepository repository) {
        this.repository = repository;
    }

    public synchronized StockItem create(String sku, int quantity) {
        var item = new StockItem(sku, quantity);
        if (repository.find(sku).isPresent()) {
            throw new DuplicateStockItemException();
        }
        repository.save(item);
        return item;
    }

    public synchronized StockItem read(String sku) {
        return repository.find(sku).orElseThrow(StockItemNotFoundException::new);
    }

    public synchronized StockItem add(String sku, int amount) {
        var updated = read(sku).add(amount);
        repository.save(updated);
        return updated;
    }

    public synchronized StockItem remove(String sku, int amount) {
        var updated = read(sku).remove(amount);
        repository.save(updated);
        return updated;
    }

    public static class DuplicateStockItemException extends RuntimeException {
        public DuplicateStockItemException() {
            super("Stock item already exists");
        }
    }

    public static class StockItemNotFoundException extends RuntimeException {
        public StockItemNotFoundException() {
            super("Stock item not found");
        }
    }
}
