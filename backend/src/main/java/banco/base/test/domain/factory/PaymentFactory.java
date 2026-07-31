package banco.base.test.domain.factory;

import banco.base.test.domain.model.Payment;
import banco.base.test.domain.valueobject.Amount;
import banco.base.test.domain.valueobject.Concept;
import banco.base.test.domain.valueobject.Payee;
import banco.base.test.domain.valueobject.Payer;

import java.math.BigDecimal;
import java.util.UUID;

public final class PaymentFactory {

    private PaymentFactory() {
    }

    public static Payment create(String concept, int productQuantity, String payer, String payee, BigDecimal amount) {
        return Payment.create(
                UUID.randomUUID().toString(),
                new Concept(concept),
                productQuantity,
                new Payer(payer),
                new Payee(payee),
                new Amount(amount)
        );
    }
}
