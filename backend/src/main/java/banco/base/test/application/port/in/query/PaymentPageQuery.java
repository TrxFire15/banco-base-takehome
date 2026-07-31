package banco.base.test.application.port.in.query;

import banco.base.test.domain.valueobject.PaymentStatus;

public record PaymentPageQuery(
        int page,
        int size,
        PaymentStatus status
) {
}
