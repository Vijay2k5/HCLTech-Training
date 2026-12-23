package com.hcltech.day28.books;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Books API",
                version = "1.0.0",
                description = "Versioned Books API with validation, JSON/XML responses, and RFC 7807 errors."),
        servers = @Server(url = "/", description = "Same origin as the running Books API"))
public class BooksApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BooksApiApplication.class, args);
    }
}
