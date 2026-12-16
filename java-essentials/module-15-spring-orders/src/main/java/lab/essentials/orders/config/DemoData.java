package lab.essentials.orders.config;

import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

@Configuration
public class DemoData {

    @Bean
    @ConditionalOnProperty(name = "lab.seed.enabled", havingValue = "true")
    CommandLineRunner seed(DataSource dataSource) {
        return args -> new ResourceDatabasePopulator(
                new ClassPathResource("db/seed/01-catalog.sql"),
                new ClassPathResource("db/seed/02-orders.sql")).execute(dataSource);
    }
}
