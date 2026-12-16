package lab.essentials.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"lab.seed.enabled=false", "spring.datasource.url=jdbc:h2:mem:orders-docs-test;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
class OpenApiIntegrationTest {
    @Autowired MockMvc mvc;

    @Test
    void specificationIncludesAllControllerOperationsAndSchemas() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Spring Orders API"))
                .andExpect(jsonPath("$.paths['/api/customers'].get").exists())
                .andExpect(jsonPath("$.paths['/api/customers'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/customers/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/customers/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/categories'].get").exists())
                .andExpect(jsonPath("$.paths['/api/categories'].post").exists())
                .andExpect(jsonPath("$.paths['/api/categories/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/categories/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/categories/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/products'].get").exists())
                .andExpect(jsonPath("$.paths['/api/products'].post").exists())
                .andExpect(jsonPath("$.paths['/api/products/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/products/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/products/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/orders'].get").exists())
                .andExpect(jsonPath("$.paths['/api/orders'].post.requestBody.required").value(true))
                .andExpect(jsonPath("$.paths['/api/orders/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/orders/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/orders/{id}/payment'].post").exists())
                .andExpect(jsonPath("$.paths['/api/orders/{id}/status'].patch").exists())
                .andExpect(jsonPath("$.components.schemas.OrderRequest").exists())
                .andExpect(jsonPath("$.components.schemas.OrderResponse").exists());
    }

    @Test
    void swaggerUiRedirectsToAnAvailablePageAndLoadsItsConfiguration() throws Exception {
        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/swagger-ui/index.html")));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));
        mvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("/v3/api-docs"));
    }

    @Test
    void disabledSeedLeavesTheDatabaseEmpty() throws Exception {
        mvc.perform(get("/api/customers")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/categories")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/orders")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }
}
