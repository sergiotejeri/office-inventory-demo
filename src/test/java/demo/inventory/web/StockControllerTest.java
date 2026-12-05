package demo.inventory.web;

import demo.inventory.application.StockRepository;
import demo.inventory.application.StockService;
import demo.inventory.domain.StockItem;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        Map<String, StockItem> items = new HashMap<>();
        StockRepository repository = new StockRepository() {
            public Optional<StockItem> find(String sku) {
                return Optional.ofNullable(items.get(sku));
            }
            public void save(StockItem item) {
                items.put(item.sku(), item);
            }
        };
        mvc = MockMvcBuilders.standaloneSetup(new StockController(new StockService(repository))).build();
    }

    @Test
    void createThenReadReturnsPersistedQuantity() throws Exception {
        create("PEN-BOX", 5);
        mvc.perform(get("/stock/PEN-BOX"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("PEN-BOX"))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void duplicateReturnsConflict() throws Exception {
        create("PEN-BOX", 5);
        mvc.perform(post("/stock").contentType(APPLICATION_JSON)
                        .content("{\"sku\":\"PEN-BOX\",\"quantity\":20}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stock item already exists"));
    }

    @Test
    void missingItemReturnsNotFound() throws Exception {
        mvc.perform(get("/stock/MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Stock item not found"));
    }

    @Test
    void addAndRemoveReturnUpdatedQuantity() throws Exception {
        create("PEN-BOX", 5);
        mvc.perform(post("/stock/PEN-BOX/add").contentType(APPLICATION_JSON).content("{\"amount\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(8));
        mvc.perform(post("/stock/PEN-BOX/remove").contentType(APPLICATION_JSON).content("{\"amount\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(6));
    }

    @Test
    void absentQuantityIsRejected() throws Exception {
        mvc.perform(post("/stock").contentType(APPLICATION_JSON).content("{\"sku\":\"PEN-BOX\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity is required"));
    }

    @Test
    void insufficientStockReturnsBadRequestWithoutChange() throws Exception {
        create("PEN-BOX", 5);
        mvc.perform(post("/stock/PEN-BOX/remove").contentType(APPLICATION_JSON).content("{\"amount\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Not enough stock"));
        mvc.perform(get("/stock/PEN-BOX")).andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void overflowReturnsBadRequest() throws Exception {
        create("PEN-BOX", Integer.MAX_VALUE);
        mvc.perform(post("/stock/PEN-BOX/add").contentType(APPLICATION_JSON).content("{\"amount\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity exceeds allowed range"));
    }

    private void create(String sku, int quantity) throws Exception {
        mvc.perform(post("/stock").contentType(APPLICATION_JSON)
                        .content("{\"sku\":\"" + sku + "\",\"quantity\":" + quantity + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value(sku))
                .andExpect(jsonPath("$.quantity").value(quantity));
    }
}
