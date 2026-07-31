package banco.base.test.application.port.in.command;

import banco.base.test.domain.valueobject.PaymentStatus;

public record UpdatePaymentStatusCommand(
        String paymentId,
        PaymentStatus status
) {
}
