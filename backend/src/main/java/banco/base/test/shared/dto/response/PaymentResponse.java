package banco.base.test.shared.dto.response;

import banco.base.test.domain.valueobject.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record PaymentResponse(
        String id,
        String concept,
        Integer productQuantity,
        String payer,
        String payee,
        BigDecimal totalAmount,
        PaymentStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
}
