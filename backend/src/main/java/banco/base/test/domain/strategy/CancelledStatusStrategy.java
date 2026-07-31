package banco.base.test.domain.strategy;

import banco.base.test.domain.valueobject.PaymentStatus;

public class CancelledStatusStrategy implements StatusTransitionStrategy {

    @Override
    public boolean canTransitionTo(PaymentStatus target) {
        return false;
    }
}
