package banco.base.test.application.port.in.command;

import java.math.BigDecimal;

public record CreatePaymentCommand(
        String concept,
        int productQuantity,
        String payer,
        String payee,
        BigDecimal amount
) {
}
