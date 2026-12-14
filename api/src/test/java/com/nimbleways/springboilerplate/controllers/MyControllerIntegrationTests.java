package com.nimbleways.springboilerplate.controllers;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MyControllerIntegrationTests {
    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        public Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private Clock clock;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Test
    public void processOrderShouldReturn() throws Exception {
        LocalDate today = LocalDate.now(clock);
        List<Product> allProducts = createProducts(today);
        Set<Product> orderItems = new HashSet<>(allProducts);
        Order order = createOrder(orderItems);
        productRepository.saveAll(allProducts);
        order = orderRepository.save(order);

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId())
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        Order resultOrder = orderRepository.findById(order.getId()).orElseThrow();
        assertEquals(order.getId(), resultOrder.getId());

        assertEquals(29, findAvailableByName("USB Cable"));
        assertEquals(0, findAvailableByName("USB Dongle"));
        assertEquals(29, findAvailableByName("Butter"));
        assertEquals(0, findAvailableByName("Milk"));
        assertEquals(29, findAvailableByName("Watermelon"));
        assertEquals(30, findAvailableByName("Grapes"));

        verify(notificationService).sendDelayNotification(10, "USB Dongle");
        verify(notificationService).sendExpirationNotification("Milk", today.minusDays(2));
        verify(notificationService).sendOutOfStockNotification("Grapes");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void processOrder_shouldHandleNormalProductCases() throws Exception {
        Product inStock = productRepository.save(new Product(null, 5, 2, "NORMAL", "NormalInStock", null, null, null));
        Product outOfStockWithLead = productRepository.save(new Product(null, 8, 0, "NORMAL", "NormalDelay", null, null, null));
        Product outOfStockNoLead = productRepository.save(new Product(null, 0, 0, "NORMAL", "NormalZeroLead", null, null, null));
        Order order = orderRepository.save(createOrder(Set.of(inStock, outOfStockWithLead, outOfStockNoLead)));

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId())
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        assertEquals(1, findAvailableByName("NormalInStock"));
        assertEquals(0, findAvailableByName("NormalDelay"));
        assertEquals(0, findAvailableByName("NormalZeroLead"));
        verify(notificationService).sendDelayNotification(8, "NormalDelay");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void processOrder_shouldHandleSeasonalBoundaryAndOutOfStockCases() throws Exception {
        LocalDate today = LocalDate.now(clock);
        Product inSeasonInStock = productRepository.save(new Product(
                null, 5, 4, "SEASONAL", "InSeasonInStock",
                null, today.minusDays(1), today.plusDays(1)));
        Product inSeasonOutOfStockDelayOk = productRepository.save(new Product(
                null, 5, 0, "SEASONAL", "InSeasonDelayBoundary",
                null, today.minusDays(2), today.plusDays(5)));
        Product inSeasonOutOfStockExceedsEnd = productRepository.save(new Product(
                null, 6, 0, "SEASONAL", "SeasonExceedsEnd",
                null, today.minusDays(2), today.plusDays(5)));
        Product onSeasonStartDate = productRepository.save(new Product(
                null, 3, 7, "SEASONAL", "OnStartDate",
                null, today, today.plusDays(10)));
        Product onSeasonEndDateWithLead = productRepository.save(new Product(
                null, 1, 7, "SEASONAL", "OnEndDateWithLead",
                null, today.minusDays(10), today));
        Product onSeasonEndDateZeroLead = productRepository.save(new Product(
                null, 0, 7, "SEASONAL", "OnEndDateZeroLead",
                null, today.minusDays(10), today));
        Product beforeSeason = productRepository.save(new Product(
                null, 5, 9, "SEASONAL", "BeforeSeason",
                null, today.plusDays(2), today.plusDays(30)));
        Product beforeSeasonExceedingEnd = productRepository.save(new Product(
                null, 40, 9, "SEASONAL", "BeforeSeasonExceedingEnd",
                null, today.plusDays(2), today.plusDays(30)));

        Order order = orderRepository.save(createOrder(Set.of(
                inSeasonInStock,
                inSeasonOutOfStockDelayOk,
                inSeasonOutOfStockExceedsEnd,
                onSeasonStartDate,
                onSeasonEndDateWithLead,
                onSeasonEndDateZeroLead,
                beforeSeason,
                beforeSeasonExceedingEnd)));

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId())
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        assertEquals(3, findAvailableByName("InSeasonInStock"));
        assertEquals(0, findAvailableByName("InSeasonDelayBoundary"));
        assertEquals(0, findAvailableByName("SeasonExceedsEnd"));
        assertEquals(7, findAvailableByName("OnStartDate"));
        assertEquals(0, findAvailableByName("OnEndDateWithLead"));
        assertEquals(7, findAvailableByName("OnEndDateZeroLead"));
        assertEquals(9, findAvailableByName("BeforeSeason"));
        assertEquals(0, findAvailableByName("BeforeSeasonExceedingEnd"));

        verify(notificationService).sendDelayNotification(5, "InSeasonDelayBoundary");
        verify(notificationService).sendOutOfStockNotification("SeasonExceedsEnd");
        verify(notificationService).sendDelayNotification(3, "OnStartDate");
        verify(notificationService).sendOutOfStockNotification("OnEndDateWithLead");
        verify(notificationService).sendDelayNotification(0, "OnEndDateZeroLead");
        verify(notificationService).sendOutOfStockNotification("BeforeSeason");
        verify(notificationService).sendOutOfStockNotification("BeforeSeasonExceedingEnd");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void processOrder_shouldHandleExpirableBoundaryCases() throws Exception {
        LocalDate today = LocalDate.now(clock);
        Product validTomorrow = productRepository.save(new Product(
                null, 5, 3, "EXPIRABLE", "ValidTomorrow",
                today.plusDays(1), null, null));
        Product expiresToday = productRepository.save(new Product(
                null, 5, 3, "EXPIRABLE", "ExpiresToday",
                today, null, null));
        Product expiredPast = productRepository.save(new Product(
                null, 5, 3, "EXPIRABLE", "ExpiredPast",
                today.minusDays(1), null, null));
        Product validOutOfStock = productRepository.save(new Product(
                null, 5, 0, "EXPIRABLE", "ValidOutOfStock",
                today.plusDays(5), null, null));

        Order order = orderRepository.save(createOrder(Set.of(
                validTomorrow, expiresToday, expiredPast, validOutOfStock)));

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId())
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        assertEquals(2, findAvailableByName("ValidTomorrow"));
        assertEquals(0, findAvailableByName("ExpiresToday"));
        assertEquals(0, findAvailableByName("ExpiredPast"));
        assertEquals(0, findAvailableByName("ValidOutOfStock"));

        verify(notificationService).sendExpirationNotification("ExpiresToday", today);
        verify(notificationService).sendExpirationNotification("ExpiredPast", today.minusDays(1));
        verify(notificationService).sendExpirationNotification("ValidOutOfStock", today.plusDays(5));
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void processOrder_shouldHandleEmptyOrderWithoutNotifications() throws Exception {
        Order emptyOrder = orderRepository.save(createOrder(Set.of()));

        mockMvc.perform(post("/orders/{orderId}/processOrder", emptyOrder.getId())
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(emptyOrder.getId()));

        verifyNoInteractions(notificationService);
    }

    private Integer findAvailableByName(String name) {
        return productRepository.findFirstByName(name).orElseThrow().getAvailable();
    }

    private static Order createOrder(Set<Product> products) {
        Order order = new Order();
        order.setItems(products);
        return order;
    }

    private static List<Product> createProducts(LocalDate today) {
        List<Product> products = new ArrayList<>();
        products.add(new Product(null, 15, 30, "NORMAL", "USB Cable", null, null, null));
        products.add(new Product(null, 10, 0, "NORMAL", "USB Dongle", null, null, null));
        products.add(new Product(null, 15, 30, "EXPIRABLE", "Butter", today.plusDays(26), null, null));
        products.add(new Product(null, 90, 6, "EXPIRABLE", "Milk", today.minusDays(2), null, null));
        products.add(new Product(null, 15, 30, "SEASONAL", "Watermelon", null, today.minusDays(2),
                today.plusDays(58)));
        products.add(new Product(null, 15, 30, "SEASONAL", "Grapes", null, today.plusDays(180),
                today.plusDays(240)));
        return products;
    }
}

