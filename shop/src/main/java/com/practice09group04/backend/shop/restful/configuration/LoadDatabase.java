package com.practice09group04.backend.shop.restful.configuration;

import com.practice09group04.backend.shop.restful.entity.Inventory;
import com.practice09group04.backend.shop.restful.entity.Product;
import com.practice09group04.backend.shop.restful.entity.User;
import com.practice09group04.backend.shop.restful.entity.Warehouse;
import com.practice09group04.backend.shop.restful.repository.InventoryRepository;
import com.practice09group04.backend.shop.restful.repository.ProductRepository;
import com.practice09group04.backend.shop.restful.repository.UserRepository;
import com.practice09group04.backend.shop.restful.repository.WarehouseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initDatabase(ProductRepository productRepository,
                                   WarehouseRepository warehouseRepository,
                                   InventoryRepository inventoryRepository,
                                   UserRepository userRepository) {
        return args -> {

            if (userRepository.count() < 1) {
                log.info("Creating users");
                userRepository.save(new User(true));
                log.info("Created test user.");
            }

            // Check if there are already two products in the shop
            if (productRepository.count() < 2) {
                log.info("Preloading " + productRepository.save(new Product(
                        "Cup", "Cups for coffee", 10)));
                log.info("Preloading " + productRepository.save(new Product(
                        "Suitcase", "Suitcase for traveling", 100
                )));
            } else {
                log.info("Two or more employees already exist. Skipping data preload.");
            }

            if (warehouseRepository.count() < 2) {
                log.info("Preloading " + warehouseRepository.save(new Warehouse(
                        "Center Warehouse", "Next the shop"
                )));
                log.info("Preloading " + warehouseRepository.save(new Warehouse(
                        "South Warehouse", "On the south of the shop"
                )));
            }

            if (inventoryRepository.count() < 4) {
                Product cup = productRepository.findByProductName("Cup").orElse(null);
                Product suitcase = productRepository.findByProductName("Suitcase").orElse(null);
                Warehouse center = warehouseRepository.findByWarehouseName("Center Warehouse").orElse(null);
                Warehouse south = warehouseRepository.findByWarehouseName("South Warehouse").orElse(null);

                if (cup != null && center != null) {
                    // Save the Inventory entity, ensuring that the entities are managed
                    log.info("Preloading " + inventoryRepository.save(new Inventory(center, cup,10)));
                }
                if (suitcase != null && center != null) {
                    log.info("Preloading " + inventoryRepository.save(new Inventory(center, suitcase,20)));
                }
                if (cup != null && south != null) {
                    log.info("Preloading " + inventoryRepository.save(new Inventory(south, cup, 5)));
                }
                if (suitcase != null && south != null) {
                    log.info("Preloading " + inventoryRepository.save(new Inventory(south, suitcase, 10)));
                }
            }
        };
    }
}