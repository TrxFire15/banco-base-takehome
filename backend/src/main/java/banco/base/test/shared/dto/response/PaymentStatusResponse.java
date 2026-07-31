package banco.base.test.shared.dto.response;

import lombok.Builder;

@Builder
public record PaymentStatusResponse(
        String id,
        String status
) {
}
