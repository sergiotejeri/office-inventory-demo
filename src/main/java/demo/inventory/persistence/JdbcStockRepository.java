package demo.inventory.persistence;

import demo.inventory.application.StockRepository;
import demo.inventory.domain.StockItem;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;

/** PostgreSQL adapter for the office inventory repository. */
public final class JdbcStockRepository implements StockRepository {
    private static final String FIND =
            "SELECT sku, quantity FROM office_stock WHERE sku = ?";
    private static final String SAVE =
            "INSERT INTO office_stock (sku, quantity) VALUES (?, ?) "
                    + "ON CONFLICT (sku) DO UPDATE SET quantity = EXCLUDED.quantity";

    private final JdbcTemplate jdbc;

    public JdbcStockRepository(JdbcTemplate jdbc) {
        this.jdbc = Objects.requireNonNull(jdbc, "jdbc");
    }

    @Override
    public Optional<StockItem> find(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        return jdbc.query(FIND,
                (rs, rowNum) -> new StockItem(rs.getString("sku"), rs.getInt("quantity")),
                sku).stream().findFirst();
    }

    @Override
    public void save(StockItem item) {
        Objects.requireNonNull(item, "item");
        int affected = jdbc.update(SAVE, item.sku(), item.quantity());
        if (affected != 1) {
            throw new IllegalStateException("Unexpected number of stock rows updated: " + affected);
        }
    }
}
