package catalog_service.infrastructure.config;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.function.Supplier;

@Component
public class TransactionalExecutor {

    private final TransactionTemplate transactionTemplate;

    public TransactionalExecutor(TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
    }

    public <T> T execute(Supplier<T> action) {
        return transactionTemplate.execute(status -> action.get());
    }

    public void executeVoid(Runnable action) {
        transactionTemplate.executeWithoutResult(status -> action.run());
    }
}