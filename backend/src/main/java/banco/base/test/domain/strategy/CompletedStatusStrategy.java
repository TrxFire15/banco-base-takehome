package banco.base.test.domain.strategy;

import banco.base.test.domain.valueobject.PaymentStatus;

public class CompletedStatusStrategy implements StatusTransitionStrategy {

    @Override
    public boolean canTransitionTo(PaymentStatus target) {
        return false;
    }
}
