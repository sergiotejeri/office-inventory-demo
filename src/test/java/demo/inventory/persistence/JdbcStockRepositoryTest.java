package demo.inventory.persistence;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import demo.inventory.domain.StockItem;
import java.lang.reflect.Proxy;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

class JdbcStockRepositoryTest {
    private final StubJdbc jdbc = new StubJdbc();
    private final JdbcStockRepository repository = new JdbcStockRepository(jdbc);

    @Test
    void mapsExistingRecordFromDatabase() {
        jdbc.record = new StockItem("paper", 10);
        assertEquals(Optional.of(jdbc.record), repository.find("paper"));
        assertTrue(jdbc.sql.startsWith("SELECT sku, quantity"));
        assertArrayEquals(new Object[] {"paper"}, jdbc.arguments);
    }

    @Test
    void returnsEmptyWhenSkuIsNotFound() {
        assertTrue(repository.find("folders").isEmpty());
        assertArrayEquals(new Object[] {"folders"}, jdbc.arguments);
    }

    @Test
    void upsertsSkuAndQuantity() {
        repository.save(new StockItem("pens", 0));
        assertTrue(jdbc.sql.contains("INSERT INTO office_stock"));
        assertTrue(jdbc.sql.contains("ON CONFLICT (sku) DO UPDATE SET quantity"));
        assertArrayEquals(new Object[] {"pens", 0}, jdbc.arguments);
    }

    @Test
    void rejectsMissingSku() {
        assertThrows(IllegalArgumentException.class, () -> repository.find(null));
        assertThrows(IllegalArgumentException.class, () -> repository.find(" "));
    }

    @Test
    void rejectsMissingDependenciesAndItems() {
        assertThrows(NullPointerException.class, () -> new JdbcStockRepository(null));
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }

    @Test
    void reportsUnexpectedUpdateResult() {
        jdbc.affectedRows = 0;
        assertThrows(IllegalStateException.class, () -> repository.save(new StockItem("paper", 3)));
    }

    private static class StubJdbc extends JdbcTemplate {
        StockItem record;
        int affectedRows = 1;
        String sql;
        Object[] arguments;

        @Override
        public <T> List<T> query(String sql, RowMapper<T> mapper, Object... args) {
            this.sql = sql;
            this.arguments = args;
            if (record == null) {
                return List.of();
            }
            var rs = (ResultSet) Proxy.newProxyInstance(
                    ResultSet.class.getClassLoader(), new Class<?>[] {ResultSet.class},
                    (proxy, method, methodArgs) -> switch (method.getName()) {
                        case "getString" -> record.sku();
                        case "getInt" -> record.quantity();
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
            try {
                return List.of(mapper.mapRow(rs, 0));
            } catch (SQLException e) {
                throw new AssertionError(e);
            }
        }

        @Override
        public int update(String sql, Object... args) {
            this.sql = sql;
            this.arguments = args;
            return affectedRows;
        }
    }
}
