package banco.base.test.domain.valueobject;

import java.math.BigDecimal;

public record Amount(BigDecimal value) {

    public Amount {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }
}
