package mikhailov.dev.demo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
public class SelfInvocationDemo {

    public void outerMethod() {
        log.info("outerMethod() transactionActive={}",
                TransactionSynchronizationManager.isActualTransactionActive());
        this.innerMethod();
    }

    @Transactional
    public void innerMethod() {
        log.info("innerMethod() transactionActive={}",
                TransactionSynchronizationManager.isActualTransactionActive());
    }
}
