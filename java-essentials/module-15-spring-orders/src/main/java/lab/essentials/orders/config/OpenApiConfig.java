package lab.essentials.orders.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI ordersOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Spring Orders API")
                .version("1.0")
                .description("A local learning API for customers, categories, products, and orders. "
                        + "Data is stored in memory and requests change the running database."));
    }
}
