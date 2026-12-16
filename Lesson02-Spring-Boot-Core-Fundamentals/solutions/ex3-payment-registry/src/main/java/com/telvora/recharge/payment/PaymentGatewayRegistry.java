package com.telvora.recharge.payment;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds the gateway for the payment method the customer picked in the MyTelvora app.
 *
 * Spring injects EVERY PaymentGateway bean into the map, keyed by bean name:
 *   upiPaymentGateway -> UpiPaymentGateway, cardPaymentGateway -> ..., walletPaymentGateway -> ...
 * A new gateway class is picked up automatically: no change here, no if/else chain.
 */
@Component
public class PaymentGatewayRegistry {

    private static final String SUFFIX = "PaymentGateway";

    private final Map<String, PaymentGateway> gatewaysByBeanName;

    public PaymentGatewayRegistry(Map<String, PaymentGateway> gatewaysByBeanName) {
        this.gatewaysByBeanName = gatewaysByBeanName;
        System.out.println("[init] PaymentGatewayRegistry created with " + gatewaysByBeanName.keySet());
    }

    /** "UPI" -> upiPaymentGateway, "CARD" -> cardPaymentGateway, "WALLET" -> walletPaymentGateway. */
    public PaymentGateway forMethod(String method) {
        PaymentGateway gateway = gatewaysByBeanName.get(method.toLowerCase(Locale.ROOT) + SUFFIX);
        if (gateway == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + method
                    + ". Supported: " + supportedMethods());
        }
        return gateway;
    }

    public List<String> supportedMethods() {
        return gatewaysByBeanName.keySet().stream()
                .map(name -> name.replace(SUFFIX, "").toUpperCase(Locale.ROOT))
                .sorted()
                .toList();
    }
}
