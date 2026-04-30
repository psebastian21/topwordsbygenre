package com.psebastian21.topwordsbygenre;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
//@Testcontainers
class TopwordsbygenreApplicationTests {

    @SuppressWarnings("resource")
    /*@Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("topwordsbygenre")
            .withUsername("postgres")
            .withPassword("postgres");*/

    /*@DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }*/

    @Test
    void contextLoads() {
    }

}
