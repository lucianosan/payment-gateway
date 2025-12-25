package com.ionic.payment.infrastructure.adapters.output.gateway;

import com.ionic.payment.domain.model.Payment;
import com.ionic.payment.domain.ports.out.PaymentGatewayIntegrationPort;
import org.springframework.stereotype.Component;

@Component
public class ExternalPaymentGatewayAdapter implements PaymentGatewayIntegrationPort {

    @Override
    public void processPayment(Payment payment) {
        String method = payment.getMethod();
        
        if (method == null) {
            System.out.println("No payment method specified. Skipping external integration.");
            return;
        }

        switch (method.toUpperCase()) {
            case "PAYPAL":
                processPayPal(payment);
                break;
            case "MERCADOPAGO":
                processMercadoPago(payment);
                break;
            case "CREDIT_CARD":
                processCreditCard(payment);
                break;
            default:
                System.out.println("Unknown payment method: " + method);
        }
    }

    private void processPayPal(Payment payment) {
        // Aqui chamaríamos o SDK do PayPal ou API REST
        System.out.println("Integrating with PayPal for payment: " + payment.getId());
        // Simular chamada de API
    }

    private void processMercadoPago(Payment payment) {
        // Aqui chamaríamos o SDK do MercadoPago ou API REST
        System.out.println("Integrating with MercadoPago for payment: " + payment.getId());
    }

    private void processCreditCard(Payment payment) {
        System.out.println("Processing Credit Card directly: " + payment.getId());
    }
}
