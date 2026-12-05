package demo.inventory.web;

import demo.inventory.application.StockService;
import demo.inventory.domain.StockItem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stock")
public class StockController {
    private final StockService stock;

    public StockController(StockService stock) {
        this.stock = stock;
    }

    @PostMapping
    public ResponseEntity<StockItem> create(@RequestBody CreateItem request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(stock.create(request.sku(), required(request.quantity())));
    }

    @GetMapping("/{sku}")
    public StockItem read(@PathVariable("sku") String sku) {
        return stock.read(sku);
    }

    @PostMapping("/{sku}/add")
    public StockItem add(@PathVariable("sku") String sku, @RequestBody ChangeQuantity request) {
        return stock.add(sku, required(request.amount()));
    }

    @PostMapping("/{sku}/remove")
    public StockItem remove(@PathVariable("sku") String sku, @RequestBody ChangeQuantity request) {
        return stock.remove(sku, required(request.amount()));
    }

    private static int required(Integer value) {
        if (value == null) {
            throw new IllegalArgumentException("Quantity is required");
        }
        return value;
    }

    @ExceptionHandler(StockService.DuplicateStockItemException.class)
    public ResponseEntity<ApiError> duplicate(StockService.DuplicateStockItemException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(StockService.StockItemNotFoundException.class)
    public ResponseEntity<ApiError> notFound(StockService.StockItemNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> invalid(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<ApiError> overflow() {
        return ResponseEntity.badRequest().body(new ApiError("Quantity exceeds allowed range"));
    }

    public record CreateItem(String sku, Integer quantity) {}
    public record ChangeQuantity(Integer amount) {}
    public record ApiError(String message) {}
}
