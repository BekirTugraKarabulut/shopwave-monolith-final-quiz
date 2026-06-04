package com.shopwave;

import com.shopwave.domain.AuditLog;
import com.shopwave.domain.Category;
import com.shopwave.domain.Customer;
import com.shopwave.domain.Order;
import com.shopwave.domain.OrderItem;
import com.shopwave.domain.Product;
import com.shopwave.repository.AuditLogRepository;
import com.shopwave.repository.CategoryRepository;
import com.shopwave.repository.CustomerRepository;
import com.shopwave.repository.OrderRepository;
import com.shopwave.repository.ProductRepository;
import com.shopwave.service.InventoryService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * ShopWave Order Service — e-ticaret sipariş servisi.
 *
 * Mimari Notlar: ───────────── Inventory ayrı bir Spring Boot uygulamasına
 * taşınmıştır. Bu uygulama katalog ve sipariş akışını yönetir, stok işlemleri
 * için inventory-service'e HTTP ile gider.
 *
 * İlerideki lab adımlarında: 1. Ağ hataları, timeout ve tutarsızlık sorunları
 * gözlemlenecek 2. Resilience mekanizmaları (circuit breaker, retry, saga)
 * eklenecek
 */
@SpringBootApplication
@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = InventoryService.class))
@EntityScan(basePackageClasses = {AuditLog.class, Category.class, Customer.class, Order.class, OrderItem.class, Product.class})
@EnableJpaRepositories(basePackageClasses = {AuditLogRepository.class, CategoryRepository.class, CustomerRepository.class, OrderRepository.class, ProductRepository.class})
public class ShopWaveApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopWaveApplication.class, args);
    }
}
