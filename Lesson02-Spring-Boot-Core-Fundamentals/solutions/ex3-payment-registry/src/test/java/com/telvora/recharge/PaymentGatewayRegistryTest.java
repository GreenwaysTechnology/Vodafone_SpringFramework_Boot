package com.telvora.recharge;

import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.PaymentGatewayRegistry;
import com.telvora.recharge.payment.PaymentResult;
import com.telvora.recharge.payment.UpiPaymentGateway;
import com.telvora.recharge.payment.WalletPaymentGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PaymentGatewayRegistryTest {

    @Autowired
    private PaymentGatewayRegistry registry;

    @Autowired
    private PaymentGateway defaultGateway;   // single-value injection still gets the @Primary bean

    @Test
    void listsEveryGatewayBean() {
        assertEquals(List.of("CARD", "UPI", "WALLET"), registry.supportedMethods());
    }

    @Test
    void walletMethodChargesTheTelvoraWallet() {
        PaymentGateway wallet = registry.forMethod("wallet");
        PaymentResult result = wallet.charge("9876500002", new BigDecimal("299.00"));

        assertInstanceOf(WalletPaymentGateway.class, wallet);
        assertTrue(result.reference().startsWith("WALLET-9000"));
    }

    @Test
    void unknownMethodIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> registry.forMethod("BITCOIN"));
        assertEquals("Unsupported payment method: BITCOIN. Supported: [CARD, UPI, WALLET]", ex.getMessage());
    }

    @Test
    void primaryIsUnchanged() {
        assertInstanceOf(UpiPaymentGateway.class, defaultGateway);
    }
}
