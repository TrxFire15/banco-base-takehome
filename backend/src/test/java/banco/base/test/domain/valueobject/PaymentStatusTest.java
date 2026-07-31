package banco.base.test.domain.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentStatusTest {

    @Test
    void pendingCanMoveToProcessingOrCancelled() {
        assertTrue(PaymentStatus.PENDING.isValidTransition(PaymentStatus.PROCESSING));
        assertTrue(PaymentStatus.PENDING.isValidTransition(PaymentStatus.CANCELLED));
        assertFalse(PaymentStatus.PENDING.isValidTransition(PaymentStatus.COMPLETED));
    }

    @ParameterizedTest
    @EnumSource(value = PaymentStatus.class, names = {"COMPLETED", "CANCELLED"})
    void terminalStatesRejectTransitions(PaymentStatus status) {
        assertFalse(status.isValidTransition(PaymentStatus.PENDING));
    }
}
