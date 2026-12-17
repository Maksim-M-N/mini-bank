package mikhailov.dev.demo;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BeanLifecycleDemo implements BeanNameAware, ApplicationContextAware {

    public BeanLifecycleDemo() {
        log.info("Constructor");
    }

    @Override
    public void setBeanName(@NonNull String name) {
        log.info("BeanNameAware.setBeanName() beanName={}", name);
    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) {
        log.info("ApplicationContextAware.setApplicationContext() contextId={}", applicationContext.getId());
    }

    @PostConstruct
    public void init() {
        log.info("@PostConstruct");
    }

    @PreDestroy
    public void destroy() {
        log.info("@PreDestroy");
    }
}
