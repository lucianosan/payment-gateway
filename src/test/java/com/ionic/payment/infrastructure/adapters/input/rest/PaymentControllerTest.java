package com.ionic.payment.infrastructure.adapters.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.ports.in.ProcessPaymentUseCase;
import com.ionic.payment.infrastructure.config.ApplicationConfig;
import com.ionic.payment.infrastructure.config.SecurityConfig;
import com.ionic.payment.infrastructure.security.JwtAuthenticationFilter;
import com.ionic.payment.infrastructure.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PaymentController.class, properties = {
        "application.security.jwt.secret-key=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970",
        "application.security.jwt.expiration=86400000"
})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class, ApplicationConfig.class})
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProcessPaymentUseCase processPaymentUseCase;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void shouldCreatePayment() throws Exception {
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setCurrency("BRL");
        request.setDescription("Test Payment");
        request.setMethod("PAYPAL");

        Payment payment = new Payment(request.getAmount(), request.getCurrency(), request.getDescription(), request.getMethod());

        when(processPaymentUseCase.processPayment(any(), any(), any(), any())).thenReturn(payment);

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser
    void shouldGetPaymentById() throws Exception {
        UUID id = UUID.randomUUID();
        Payment payment = new Payment(new BigDecimal("100.00"), "BRL", "Test", "PAYPAL");
        
        when(processPaymentUseCase.getPaymentById(id)).thenReturn(payment);

        mockMvc.perform(get("/api/payments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(100.00));
    }
}
