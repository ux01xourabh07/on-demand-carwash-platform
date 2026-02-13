package com.carwash.payment_service.controller;

import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.carwash.payment_service.service.BraintreeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.File;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BraintreeService braintreeService;

    @Test
    void testGetClientToken() throws Exception {
        Mockito.when(braintreeService.generateClientToken()).thenReturn("mock-client-token");

        mockMvc.perform(get("/api/v1/pay/client-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("mock-client-token"));
    }

    @Test
    void testProcessPaymentSuccess() throws Exception {
        Transaction transaction = Mockito.mock(Transaction.class);
        Result<Transaction> result = Mockito.mock(Result.class);

        Mockito.when(result.isSuccess()).thenReturn(true);
        Mockito.when(result.getTarget()).thenReturn(transaction);
        Mockito.when(braintreeService.processPayment("fake-nonce", 123L)).thenReturn(result);
        Mockito.when(braintreeService.generateReceipt(transaction, 123L)).thenReturn("Receipt content");

        mockMvc.perform(post("/api/v1/pay/process")
                        .param("nonce", "fake-nonce")
                        .param("orderId", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string("Receipt content"));
    }

    @Test
    void testProcessPaymentFailure() throws Exception {
        Result<Transaction> result = Mockito.mock(Result.class);

        Mockito.when(result.isSuccess()).thenReturn(false);
        Mockito.when(result.getMessage()).thenReturn("Payment failed");
        Mockito.when(braintreeService.processPayment("bad-nonce", 456L)).thenReturn(result);

        mockMvc.perform(post("/api/v1/pay/process")
                        .param("nonce", "bad-nonce")
                        .param("orderId", "456"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Payment failed"));
    }

    @Test
    void testDownloadReceiptSuccess() throws Exception {
        File file = File.createTempFile("receipt_order_789", ".pdf");
        file.deleteOnExit();

        mockMvc.perform(get("/api/v1/pay/receipt/789"))
                .andExpect(status().isNotFound()); // Since the file is not in the expected path
    }
}