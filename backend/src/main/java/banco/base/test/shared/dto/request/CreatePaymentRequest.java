package banco.base.test.shared.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CreatePaymentRequest(
        @NotBlank @Size(min = 3, max = 100) String concept,
        @NotNull @Min(1) @Max(1000) Integer productQuantity,
        @NotBlank @Size(min = 3, max = 120) String payer,
        @NotBlank @Size(min = 3, max = 120) String payee,
        @NotNull @DecimalMin("0.01") BigDecimal totalAmount
) {
}
