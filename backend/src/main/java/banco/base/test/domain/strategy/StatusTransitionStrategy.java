package banco.base.test.domain.strategy;

import banco.base.test.domain.valueobject.PaymentStatus;

public interface StatusTransitionStrategy {

    boolean canTransitionTo(PaymentStatus target);
}
