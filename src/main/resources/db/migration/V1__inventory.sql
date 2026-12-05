CREATE TABLE office_stock (
    sku TEXT PRIMARY KEY CHECK (btrim(sku) <> ''),
    quantity INTEGER NOT NULL CHECK (quantity >= 0)
);
