package com.nimbleways.springboilerplate.infrastructure;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.infrastructure.notification.NotificationServiceAdapter;
import com.nimbleways.springboilerplate.infrastructure.persistence.JpaOrderGateway;
import com.nimbleways.springboilerplate.infrastructure.persistence.JpaProductGateway;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@UnitTest
class InfrastructureAdaptersUnitTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private NotificationService notificationService;

    @Test
    void jpaOrderGateway_shouldDelegateFindById() {
        Order order = new Order(1L, Set.of());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        JpaOrderGateway gateway = new JpaOrderGateway(orderRepository);

        assertEquals(Optional.of(order), gateway.findById(1L));
        verify(orderRepository).findById(1L);
    }

    @Test
    void jpaProductGateway_shouldDelegateSave() {
        Product product = new Product(1L, 5, 2, "NORMAL", "Item", null, null, null);
        when(productRepository.save(product)).thenReturn(product);
        JpaProductGateway gateway = new JpaProductGateway(productRepository);

        assertEquals(product, gateway.save(product));
        verify(productRepository).save(product);
    }

    @Test
    void notificationServiceAdapter_shouldDelegateAllNotifications() {
        LocalDate expiry = LocalDate.of(2026, 6, 15);
        NotificationServiceAdapter adapter = new NotificationServiceAdapter(notificationService);

        adapter.sendDelayNotification(10, "Cable");
        adapter.sendOutOfStockNotification("Grapes");
        adapter.sendExpirationNotification("Milk", expiry);

        verify(notificationService).sendDelayNotification(10, "Cable");
        verify(notificationService).sendOutOfStockNotification("Grapes");
        verify(notificationService).sendExpirationNotification("Milk", expiry);
        verifyNoMoreInteractions(notificationService);
    }
}
