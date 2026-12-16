package com.telvora.recharge.lifecycle;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.stereotype.Component;

/**
 * A BeanPostProcessor is called by the container for EVERY bean it creates:
 * once before the init callbacks (@PostConstruct) and once after them.
 * Spring itself uses this hook for @Autowired, @PostConstruct, @Async, @Transactional proxies ...
 *
 * PriorityOrdered + HIGHEST_PRECEDENCE: we run before Spring's own annotation processor,
 * so our "before" line is printed before the @PostConstruct method runs.
 */
@Component
public class LifecycleTraceBeanPostProcessor implements BeanPostProcessor, PriorityOrdered {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        if (isTraced(bean)) {
            System.out.println("[bpp] " + beanName + ": before initialisation (dependencies are injected)");
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (isTraced(bean)) {
            System.out.println("[bpp] " + beanName + ": after initialisation (ready for use)");
        }
        return bean;   // we could return a different object here, e.g. a proxy around the bean
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private boolean isTraced(Object bean) {
        return bean.getClass().isAnnotationPresent(TraceLifecycle.class);
    }
}
