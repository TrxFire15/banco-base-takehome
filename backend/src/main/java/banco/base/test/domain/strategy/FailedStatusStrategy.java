package banco.base.test.domain.strategy;

import banco.base.test.domain.valueobject.PaymentStatus;

public class FailedStatusStrategy implements StatusTransitionStrategy {

    @Override
    public boolean canTransitionTo(PaymentStatus target) {
        return target == PaymentStatus.PENDING;
    }
}
