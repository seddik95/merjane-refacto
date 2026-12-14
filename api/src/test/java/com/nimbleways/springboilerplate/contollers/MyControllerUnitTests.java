package com.nimbleways.springboilerplate.contollers;

import com.nimbleways.springboilerplate.application.ProcessOrderUseCase;
import com.nimbleways.springboilerplate.dto.product.ProcessOrderResponse;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@UnitTest
class MyControllerUnitTests {

    @Mock
    private ProcessOrderUseCase processOrderUseCase;

    @InjectMocks
    private MyController controller;

    @Test
    void processOrder_shouldDelegateToUseCaseAndReturnResponse() {
        when(processOrderUseCase.execute(42L)).thenReturn(42L);

        ProcessOrderResponse response = controller.processOrder(42L);

        assertEquals(42L, response.id());
        verify(processOrderUseCase).execute(42L);
        verifyNoMoreInteractions(processOrderUseCase);
    }

    @Test
    void processOrder_shouldPropagateNoSuchElementException_whenOrderNotFound() {
        when(processOrderUseCase.execute(999L)).thenThrow(new NoSuchElementException("Order not found"));

        assertThrows(NoSuchElementException.class, () -> controller.processOrder(999L));
        verify(processOrderUseCase).execute(999L);
    }
}

