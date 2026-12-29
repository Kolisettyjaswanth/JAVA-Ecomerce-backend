package com.hcl.store;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
public class CatalogImport implements ApplicationRunner {
    private final JdbcTemplate db;
    private final ObjectMapper mapper;

    public CatalogImport(JdbcTemplate db, ObjectMapper mapper) {
        this.db = db;
        this.mapper = mapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) throws Exception {
        // Keep the import marker even when the user deletes every product.
        db.execute("create table if not exists catalog_import (version_id int primary key)");
        if (db.queryForObject("select count(*) from catalog_import where version_id = 1", Integer.class) > 0) {
            return;
        }
        try (var input = new ClassPathResource("products.json").getInputStream()) {
            for (Product p : mapper.readValue(input, Product[].class)) {
                db.update("""
                    insert into products (id, title, price, description, category, image, rating_rate, rating_count)
                    values (?, ?, ?, ?, ?, ?, ?, ?)
                    """, p.id, p.title, p.price, p.description, p.category, p.image, p.rating.rate, p.rating.count);
            }
        }
        db.update("insert into catalog_import values (1)");
    }
}
