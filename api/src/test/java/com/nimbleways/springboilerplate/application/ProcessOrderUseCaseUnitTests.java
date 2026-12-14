package com.nimbleways.springboilerplate.application;

import com.nimbleways.springboilerplate.domain.policy.ExpirableProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.policy.NormalProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.policy.ProductOrderActions;
import com.nimbleways.springboilerplate.domain.policy.ProductOrderPolicyRegistry;
import com.nimbleways.springboilerplate.domain.policy.SeasonalProductOrderPolicy;
import com.nimbleways.springboilerplate.domain.port.NotificationGateway;
import com.nimbleways.springboilerplate.domain.port.OrderGateway;
import com.nimbleways.springboilerplate.domain.port.ProductGateway;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@UnitTest
class ProcessOrderUseCaseUnitTests {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private OrderGateway orderGateway;

    @Mock
    private ProductGateway productGateway;

    @Mock
    private NotificationGateway notificationGateway;

    private ProcessOrderUseCase useCase;

    @BeforeEach
    void setUp() {
        ProductOrderActions actions = new ProductOrderActions(productGateway, notificationGateway);
        ProductOrderPolicyRegistry registry = new ProductOrderPolicyRegistry(List.of(
                new NormalProductOrderPolicy(actions),
                new SeasonalProductOrderPolicy(actions),
                new ExpirableProductOrderPolicy(actions)));
        useCase = new ProcessOrderUseCase(orderGateway, registry, FIXED_CLOCK);
    }

    @Test
    void execute_shouldProcessAllKnownProductsUsingInjectedClockAndIgnoreUnknown() {
        LocalDate fixedDate = LocalDate.now(FIXED_CLOCK);
        Product normal = new Product(1L, 10, 2, "NORMAL", "USB Cable", null, null, null);
        Product seasonal = new Product(
                2L, 5, 0, "SEASONAL", "Watermelon",
                null, fixedDate.minusDays(5), fixedDate.plusDays(5));
        Product expirable = new Product(
                3L, 5, 4, "EXPIRABLE", "Milk",
                fixedDate, null, null);
        Product unknown = new Product(4L, 5, 3, "UNKNOWN", "Mystery", null, null, null);

        Order order = new Order(100L, Set.of(normal, seasonal, expirable, unknown));
        when(orderGateway.findById(100L)).thenReturn(Optional.of(order));

        Long resultId = useCase.execute(100L);

        assertEquals(100L, resultId);
        assertEquals(1, normal.getAvailable());
        assertEquals(0, seasonal.getAvailable());
        assertEquals(0, expirable.getAvailable());
        assertEquals(3, unknown.getAvailable());

        verify(productGateway).save(normal);
        verify(productGateway).save(seasonal);
        verify(notificationGateway).sendDelayNotification(5, "Watermelon");
        verify(notificationGateway).sendExpirationNotification("Milk", fixedDate);
        verify(productGateway).save(expirable);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void execute_shouldThrowNoSuchElementException_whenOrderDoesNotExist() {
        when(orderGateway.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> useCase.execute(404L));
        verifyNoInteractions(productGateway, notificationGateway);
    }
}
