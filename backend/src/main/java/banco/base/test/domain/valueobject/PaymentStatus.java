package banco.base.test.domain.valueobject;

import banco.base.test.domain.strategy.StatusTransitionStrategy;
import banco.base.test.domain.strategy.CancelledStatusStrategy;
import banco.base.test.domain.strategy.CompletedStatusStrategy;
import banco.base.test.domain.strategy.FailedStatusStrategy;
import banco.base.test.domain.strategy.PendingStatusStrategy;
import banco.base.test.domain.strategy.ProcessingStatusStrategy;

public enum PaymentStatus {
    PENDING(new PendingStatusStrategy()),
    PROCESSING(new ProcessingStatusStrategy()),
    COMPLETED(new CompletedStatusStrategy()),
    FAILED(new FailedStatusStrategy()),
    CANCELLED(new CancelledStatusStrategy());

    private final StatusTransitionStrategy strategy;

    PaymentStatus(StatusTransitionStrategy strategy) {
        this.strategy = strategy;
    }

    public boolean isValidTransition(PaymentStatus target) {
        return strategy.canTransitionTo(target);
    }
}
