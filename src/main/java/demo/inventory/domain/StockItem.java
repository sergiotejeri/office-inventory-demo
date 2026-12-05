package demo.inventory.domain;

/** Immutable quantity of a stock keeping unit in an office stationery catalogue. */
public record StockItem(String sku, int quantity) {

    public StockItem {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }
    }

    public StockItem add(int amount) {
        requirePositive(amount);
        return new StockItem(sku, Math.addExact(quantity, amount));
    }

    public StockItem remove(int amount) {
        requirePositive(amount);
        if (amount > quantity) {
            throw new IllegalArgumentException("Not enough stock");
        }
        return new StockItem(sku, quantity - amount);
    }

    private static void requirePositive(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
