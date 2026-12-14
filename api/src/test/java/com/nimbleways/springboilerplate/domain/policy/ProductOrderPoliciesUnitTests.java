package com.nimbleways.springboilerplate.domain.policy;

import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.domain.port.NotificationGateway;
import com.nimbleways.springboilerplate.domain.port.ProductGateway;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@UnitTest
class ProductOrderPoliciesUnitTests {

    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 6, 15);

    @Mock
    private ProductGateway productGateway;

    @Mock
    private NotificationGateway notificationGateway;

    private NormalProductOrderPolicy normalPolicy;
    private SeasonalProductOrderPolicy seasonalPolicy;
    private ExpirableProductOrderPolicy expirablePolicy;
    private ProductOrderPolicyRegistry registry;

    @BeforeEach
    void setUp() {
        ProductOrderActions actions = new ProductOrderActions(productGateway, notificationGateway);
        normalPolicy = new NormalProductOrderPolicy(actions);
        seasonalPolicy = new SeasonalProductOrderPolicy(actions);
        expirablePolicy = new ExpirableProductOrderPolicy(actions);
        registry = new ProductOrderPolicyRegistry(List.of(normalPolicy, seasonalPolicy, expirablePolicy));
    }

    @Test
    void registry_shouldResolveKnownTypesAndReturnEmptyForUnknownOrNull() {
        assertEquals(Optional.of(normalPolicy), registry.findPolicy("NORMAL"));
        assertEquals(Optional.of(seasonalPolicy), registry.findPolicy("SEASONAL"));
        assertEquals(Optional.of(expirablePolicy), registry.findPolicy("EXPIRABLE"));
        assertTrue(registry.findPolicy("UNKNOWN").isEmpty());
        assertTrue(registry.findPolicy(null).isEmpty());
        assertEquals(ProductType.NORMAL, normalPolicy.supportedType());
        assertEquals(ProductType.SEASONAL, seasonalPolicy.supportedType());
        assertEquals(ProductType.EXPIRABLE, expirablePolicy.supportedType());
    }

    @Test
    void normalPolicy_shouldDecrementStock_whenAvailableIsPositive() {
        Product product = new Product(1L, 10, 3, "NORMAL", "Cable", null, null, null);

        normalPolicy.handle(product, FIXED_TODAY);

        assertEquals(2, product.getAvailable());
        verify(productGateway).save(product);
        verifyNoInteractions(notificationGateway);
    }

    @Test
    void normalPolicy_shouldNotifyDelay_whenOutOfStockAndPositiveLeadTime() {
        Product product = new Product(2L, 7, 0, "NORMAL", "Dongle", null, null, null);

        normalPolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(productGateway).save(product);
        verify(notificationGateway).sendDelayNotification(7, "Dongle");
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void normalPolicy_shouldDoNothing_whenOutOfStockAndZeroOrNullLeadTime() {
        Product zeroLead = new Product(3L, 0, 0, "NORMAL", "Adapter", null, null, null);
        Product nullLead = new Product(4L, null, null, "NORMAL", "NullStock", null, null, null);

        normalPolicy.handle(zeroLead, FIXED_TODAY);
        normalPolicy.handle(nullLead, FIXED_TODAY);

        verifyNoInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldDecrementStock_whenStrictlyWithinSeasonAndInStock() {
        Product product = new Product(
                5L, 5, 4, "SEASONAL", "Watermelon",
                null, FIXED_TODAY.minusDays(1), FIXED_TODAY.plusDays(1));

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(3, product.getAvailable());
        verify(productGateway).save(product);
        verifyNoInteractions(notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyDelay_whenOnSeasonStartDateAndLeadTimeFitsSeason() {
        Product product = new Product(
                6L, 5, 4, "SEASONAL", "Peach",
                null, FIXED_TODAY, FIXED_TODAY.plusDays(10));

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(4, product.getAvailable());
        verify(productGateway).save(product);
        verify(notificationGateway).sendDelayNotification(5, "Peach");
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyOutOfStockAndZeroStock_whenOnSeasonEndDateWithPositiveLeadTime() {
        Product product = new Product(
                7L, 1, 5, "SEASONAL", "Cherry",
                null, FIXED_TODAY.minusDays(10), FIXED_TODAY);

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(notificationGateway).sendOutOfStockNotification("Cherry");
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyDelay_whenInSeasonOutOfStockAndLeadTimeEqualsSeasonEnd() {
        Product product = new Product(
                8L, 10, 0, "SEASONAL", "Melon",
                null, FIXED_TODAY.minusDays(5), FIXED_TODAY.plusDays(10));

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(productGateway).save(product);
        verify(notificationGateway).sendDelayNotification(10, "Melon");
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyDelayWithZeroLeadTime_whenOnSeasonEndDateAndZeroLeadTime() {
        Product product = new Product(
                9L, 0, 5, "SEASONAL", "Plum",
                null, FIXED_TODAY.minusDays(5), FIXED_TODAY);

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(5, product.getAvailable());
        verify(productGateway).save(product);
        verify(notificationGateway).sendDelayNotification(0, "Plum");
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyOutOfStockAndKeepStock_whenBeforeSeasonAndRestockWithinSeason() {
        Product product = new Product(
                10L, 5, 12, "SEASONAL", "Grapes",
                null, FIXED_TODAY.plusDays(2), FIXED_TODAY.plusDays(30));

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(12, product.getAvailable());
        verify(notificationGateway).sendOutOfStockNotification("Grapes");
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyOutOfStockAndZeroStock_whenInSeasonOutOfStockAndRestockExceedsSeasonEnd() {
        Product product = new Product(
                11L, 11, 0, "SEASONAL", "Strawberry",
                null, FIXED_TODAY.minusDays(5), FIXED_TODAY.plusDays(10));

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(notificationGateway).sendOutOfStockNotification("Strawberry");
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void seasonalPolicy_shouldNotifyOutOfStockAndZeroStock_whenAfterSeasonEndEvenIfStockRemained() {
        Product product = new Product(
                15L, 0, 8, "SEASONAL", "Raspberry",
                null, FIXED_TODAY.minusDays(20), FIXED_TODAY.minusDays(1));

        seasonalPolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(notificationGateway).sendOutOfStockNotification("Raspberry");
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void expirablePolicy_shouldDecrementStock_whenInStockAndStrictlyBeforeExpiry() {
        Product product = new Product(
                12L, 5, 3, "EXPIRABLE", "Butter",
                FIXED_TODAY.plusDays(1), null, null);

        expirablePolicy.handle(product, FIXED_TODAY);

        assertEquals(2, product.getAvailable());
        verify(productGateway).save(product);
        verifyNoInteractions(notificationGateway);
    }

    @Test
    void expirablePolicy_shouldNotifyExpirationAndZeroStock_whenExpiryDateEqualsToday() {
        Product product = new Product(
                13L, 5, 3, "EXPIRABLE", "Milk",
                FIXED_TODAY, null, null);

        expirablePolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(notificationGateway).sendExpirationNotification("Milk", FIXED_TODAY);
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }

    @Test
    void expirablePolicy_shouldNotifyExpirationAndZeroStock_whenOutOfStockEvenIfNotExpired() {
        LocalDate futureExpiry = FIXED_TODAY.plusDays(5);
        Product product = new Product(
                14L, 5, 0, "EXPIRABLE", "Cream",
                futureExpiry, null, null);

        expirablePolicy.handle(product, FIXED_TODAY);

        assertEquals(0, product.getAvailable());
        verify(notificationGateway).sendExpirationNotification("Cream", futureExpiry);
        verify(productGateway).save(product);
        verifyNoMoreInteractions(productGateway, notificationGateway);
    }
}
