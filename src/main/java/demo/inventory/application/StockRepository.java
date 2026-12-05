package demo.inventory.application;

import demo.inventory.domain.StockItem;
import java.util.Optional;

/** Persistence port for a stock item in the stationery catalogue. */
public interface StockRepository {
    Optional<StockItem> find(String sku);
    void save(StockItem item);
}
