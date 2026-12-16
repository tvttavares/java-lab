package lab.essentials.orders;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"lab.seed.enabled=false", "spring.datasource.url=jdbc:h2:mem:orders-api-test;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
class OrdersApiIntegrationTest {
    @Autowired MockMvc mvc;

    @Test
    void customerCrudReturnsLocationValidatesInputAndHandlesMissingRows() throws Exception {
        String email = unique() + "@example.test";
        long id = create("/api/customers", customerJson("Ada", email));
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(put("/api/customers/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Updated", email)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated"));
        mvc.perform(get("/api/customers")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.path").value("/api/customers/" + id));
        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"email\":\"bad\",\"phone\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.details", hasSize(3)));
        mvc.perform(get("/api/customers/not-a-number")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request format or parameter"));
    }

    @Test
    void categoryAndProductCrudSupportMultipleCategoriesAndProtectReferences() throws Exception {
        long first = create("/api/categories", "{\"name\":\"" + unique() + "\"}");
        long second = create("/api/categories", "{\"name\":\"" + unique() + "\"}");
        mvc.perform(put("/api/categories/{id}", first).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Renamed " + unique() + "\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/categories/{id}", first)).andExpect(status().isOk());
        mvc.perform(get("/api/categories")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        long product = create("/api/products", productJson("Laptop", "10.25", first + "," + second));
        mvc.perform(get("/api/products/{id}", product)).andExpect(status().isOk())
                .andExpect(jsonPath("$.categories", hasSize(2)));
        mvc.perform(put("/api/products/{id}", product).contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Updated", "12.50", Long.toString(second))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.categories", hasSize(1)))
                .andExpect(jsonPath("$.categories[0].id").value(second));
        mvc.perform(delete("/api/categories/{id}", second)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The operation violates a database constraint"));
        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(delete("/api/products/{id}", product)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/{id}", product)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/categories/{id}", first)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/categories/{id}", second)).andExpect(status().isNoContent());
    }

    @Test
    void createsOrdersWithPriceSnapshotsAndTransitionsWithOwnedPayment() throws Exception {
        long category = create("/api/categories", "{\"name\":\"" + unique() + "\"}");
        long product = create("/api/products", productJson("Book", "90.50", Long.toString(category)));
        long customer = create("/api/customers", customerJson("Order customer", unique() + "@example.test"));
        long order = create("/api/orders", orderJson(customer, product, 2));
        mvc.perform(get("/api/orders/{id}", order)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING_PAYMENT"))
                .andExpect(jsonPath("$.customer.id").value(customer))
                .andExpect(jsonPath("$.items[0].productId").value(product))
                .andExpect(jsonPath("$.items[0].subtotal").value(181.00))
                .andExpect(jsonPath("$.total").value(181.00));
        mvc.perform(put("/api/products/{id}", product).contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Book", "120.00", Long.toString(category))))
                .andExpect(status().isOk());
        mvc.perform(get("/api/orders/{id}", order)).andExpect(jsonPath("$.items[0].price").value(90.50))
                .andExpect(jsonPath("$.total").value(181.00));
        mvc.perform(patch("/api/orders/{id}/status", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PAID\"}")).andExpect(status().isConflict());
        mvc.perform(post("/api/orders/{id}/payment", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"moment\":\"2025-01-02T03:04:05Z\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.payment.moment").value("2025-01-02T03:04:05Z"))
                .andExpect(jsonPath("$.payment.id").isNumber());
        mvc.perform(post("/api/orders/{id}/payment", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"moment\":\"2025-01-02T03:04:05Z\"}")).andExpect(status().isConflict());
        mvc.perform(patch("/api/orders/{id}/status", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHIPPED\"}")).andExpect(status().isOk());
        mvc.perform(patch("/api/orders/{id}/status", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\"}")).andExpect(status().isOk());
        mvc.perform(patch("/api/orders/{id}/status", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CANCELED\"}")).andExpect(status().isConflict());
        mvc.perform(delete("/api/customers/{id}", customer)).andExpect(status().isConflict());
        mvc.perform(delete("/api/products/{id}", product)).andExpect(status().isConflict());
        mvc.perform(get("/api/orders")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(delete("/api/orders/{id}", order)).andExpect(status().isNoContent());
        mvc.perform(get("/api/orders/{id}", order)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/products/{id}", product)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/customers/{id}", customer)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/categories/{id}", category)).andExpect(status().isNoContent());
    }

    @Test
    void invalidReferencesDuplicateProductsAndBadBodiesDoNotCreatePartialOrders() throws Exception {
        long category = create("/api/categories", "{\"name\":\"" + unique() + "\"}");
        long product = create("/api/products", productJson("Book", "10.00", Long.toString(category)));
        long customer = create("/api/customers", customerJson("Test", unique() + "@example.test"));
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + customer + ",\"items\":[{\"productId\":" + product
                                + ",\"quantity\":1},{\"productId\":999999999,\"quantity\":1}]}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message", containsString("Product")));
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + customer + ",\"items\":[{\"productId\":" + product
                                + ",\"quantity\":1},{\"productId\":" + product + ",\"quantity\":2}]}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(customer, product, 0)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.details[0]", containsString("quantity")));
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{invalid"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Invalid", "-1.00", Long.toString(category))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Invalid", "1.00", "999999999")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/products/{id}", product)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/customers/{id}", customer)).andExpect(status().isNoContent());
    }

    @Test
    void duplicateEmailsProduceConflictWithoutLeakingSql() throws Exception {
        String email = unique() + "@example.test";
        long id = create("/api/customers", customerJson("One", email));
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(customerJson("Two", email)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The operation violates a database constraint"));
        mvc.perform(get("/api/customers/{id}", id)).andExpect(jsonPath("$.name").value("One"));
    }

    @Test
    void waitingOrdersCanBeCanceledButNotPaidAfterCancellation() throws Exception {
        long category = create("/api/categories", "{\"name\":\"" + unique() + "\"}");
        long product = create("/api/products", productJson("Product", "1.00", Long.toString(category)));
        long customer = create("/api/customers", customerJson("Customer", unique() + "@example.test"));
        long order = create("/api/orders", orderJson(customer, product, 1));
        mvc.perform(patch("/api/orders/{id}/status", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CANCELED\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/orders/{id}/payment", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"moment\":\"2025-01-02T03:04:05Z\"}")).andExpect(status().isConflict());
        mvc.perform(patch("/api/orders/{id}/status", order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"NOT_A_STATUS\"}")).andExpect(status().isBadRequest());
    }

    private long create(String path, String json) throws Exception {
        MvcResult result = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andExpect(header().exists("Location")).andReturn();
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private static String unique() { return UUID.randomUUID().toString(); }
    private static String customerJson(String name, String email) {
        return "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"phone\":\"555-0101\"}";
    }
    private static String productJson(String name, String price, String categories) {
        return "{\"name\":\"" + name + "\",\"description\":\"Description\",\"price\":" + price
                + ",\"imageUrl\":\"\",\"categoryIds\":[" + categories + "]}";
    }
    private static String orderJson(long customer, long product, int quantity) {
        return "{\"customerId\":" + customer + ",\"items\":[{\"productId\":" + product + ",\"quantity\":" + quantity + "}]}";
    }
}
