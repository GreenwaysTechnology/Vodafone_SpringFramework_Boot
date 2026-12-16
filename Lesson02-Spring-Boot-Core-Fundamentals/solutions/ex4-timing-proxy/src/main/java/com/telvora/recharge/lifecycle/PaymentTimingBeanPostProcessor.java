package com.telvora.recharge.lifecycle;

import com.telvora.recharge.payment.PaymentGateway;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/**
 * NFR: recharge p95 < 800 ms INCLUDING the payment provider, so we measure every charge().
 *
 * After initialisation we REPLACE each PaymentGateway bean with a JDK dynamic proxy.
 * The container stores and injects whatever this method returns: from now on,
 * everybody who asks for a PaymentGateway gets the proxy, not the original object.
 * This is exactly how Spring adds @Transactional, @Async and @Cacheable behaviour.
 */
@Component
public class PaymentTimingBeanPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (!(bean instanceof PaymentGateway target)) {
            return bean;                                     // every other bean: untouched
        }
        System.out.println("[bpp] " + beanName + ": wrapped in a timing proxy");
        return Proxy.newProxyInstance(
                PaymentGateway.class.getClassLoader(),
                new Class<?>[] {PaymentGateway.class},
                (proxy, method, args) -> {
                    long start = System.nanoTime();
                    try {
                        return method.invoke(target, args);  // call the real gateway
                    } catch (InvocationTargetException e) {
                        throw e.getCause();                  // rethrow the gateway's own exception
                    } finally {
                        if (method.getName().equals("charge")) {
                            double ms = (System.nanoTime() - start) / 1_000_000.0;
                            System.out.printf("[timing] %s.charge took %.2f ms%n", target.getClass().getSimpleName(), ms);
                        }
                    }
                });
    }
}
