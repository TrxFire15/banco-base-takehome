package banco.base.test.shared.dto.request;

import banco.base.test.domain.valueobject.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record UpdatePaymentStatusRequest(
        @NotNull PaymentStatus status
) {
}
