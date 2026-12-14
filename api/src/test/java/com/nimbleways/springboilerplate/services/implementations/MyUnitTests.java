package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.domain.policy.ProductOrderActions;
import com.nimbleways.springboilerplate.domain.port.NotificationGateway;
import com.nimbleways.springboilerplate.domain.port.ProductGateway;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@UnitTest
public class MyUnitTests {

    @Mock
    private NotificationGateway notificationGateway;

    @Mock
    private ProductGateway productGateway;

    @InjectMocks
    private ProductOrderActions productOrderActions;

    @Test
    public void notifyDelay_shouldSaveProductAndSendNotification() {
        Product product = new Product(null, 15, 0, "NORMAL", "RJ45 Cable", null, null, null);
        when(productGateway.save(product)).thenReturn(product);

        productOrderActions.notifyDelay(product, product.getLeadTime());

        assertEquals(0, product.getAvailable());
        assertEquals(15, product.getLeadTime());
        verify(productGateway).save(product);
        verify(notificationGateway).sendDelayNotification(15, "RJ45 Cable");
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    public void fulfillAvailable_shouldDecrementStockAndSaveProduct() {
        Product product = new Product(null, 10, 4, "NORMAL", "Mouse", null, null, null);
        when(productGateway.save(product)).thenReturn(product);

        productOrderActions.fulfillAvailable(product);

        assertEquals(3, product.getAvailable());
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    public void notifyOutOfStock_shouldResetStockOnlyWhenRequested() {
        Product resetProduct = new Product(null, 10, 4, "SEASONAL", "Berry", null, null, null);
        Product keepProduct = new Product(null, 10, 4, "SEASONAL", "Grapes", null, null, null);

        productOrderActions.notifyOutOfStock(resetProduct, true);
        productOrderActions.notifyOutOfStock(keepProduct, false);

        assertEquals(0, resetProduct.getAvailable());
        assertEquals(4, keepProduct.getAvailable());
        verify(notificationGateway).sendOutOfStockNotification("Berry");
        verify(productGateway).save(resetProduct);
        verify(notificationGateway).sendOutOfStockNotification("Grapes");
        verify(productGateway).save(keepProduct);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    public void notifyExpiration_shouldNotifyAndZeroStock() {
        LocalDate expiry = LocalDate.of(2026, 6, 15);
        Product product = new Product(null, 10, 6, "EXPIRABLE", "Milk", expiry, null, null);

        productOrderActions.notifyExpiration(product);

        assertEquals(0, product.getAvailable());
        verify(notificationGateway).sendExpirationNotification("Milk", expiry);
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }
}

