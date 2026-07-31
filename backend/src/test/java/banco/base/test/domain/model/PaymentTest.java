package banco.base.test.domain.model;

import banco.base.test.domain.exception.InvalidStatusTransitionException;
import banco.base.test.domain.factory.PaymentFactory;
import banco.base.test.domain.valueobject.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    @Test
    void createsPaymentWithPendingStatusAndDomainEvent() {
        Payment payment = PaymentFactory.create(
                "Office supplies",
                3,
                "Alice Smith",
                "Supply Co",
                new BigDecimal("250.00")
        );

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getDomainEvents()).hasSize(1);
    }

    @Test
    void changesStatusAndRegistersEvent() {
        Payment payment = PaymentFactory.create(
                "Consulting fee",
                1,
                "Bob Jones",
                "Consulting LLC",
                new BigDecimal("900.00")
        );

        payment.changeStatus(PaymentStatus.PROCESSING);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PROCESSING);
        assertThat(payment.getDomainEvents()).hasSize(2);
    }

    @Test
    void rejectsInvalidStatusTransition() {
        Payment payment = PaymentFactory.create(
                "Subscription",
                1,
                "Carol White",
                "SaaS Inc",
                new BigDecimal("49.99")
        );

        assertThatThrownBy(() -> payment.changeStatus(PaymentStatus.COMPLETED))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void pullDomainEventsClearsPendingEvents() {
        Payment payment = PaymentFactory.create(
                "License renewal",
                1,
                "Dan Green",
                "Vendor Ltd",
                new BigDecimal("1200.00")
        );

        assertThat(payment.pullDomainEvents()).hasSize(1);
        assertThat(payment.getDomainEvents()).isEmpty();
    }
}
