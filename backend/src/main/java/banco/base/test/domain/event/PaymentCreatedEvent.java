package banco.base.test.domain.event;

import banco.base.test.domain.valueobject.Amount;
import banco.base.test.domain.valueobject.Concept;
import banco.base.test.domain.valueobject.Payee;
import banco.base.test.domain.valueobject.Payer;
import banco.base.test.domain.valueobject.PaymentStatus;

import java.time.Instant;
import java.util.UUID;

public record PaymentCreatedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String paymentId,
        Concept concept,
        int productQuantity,
        Payer payer,
        Payee payee,
        Amount amount,
        PaymentStatus status
) implements DomainEvent {

    public PaymentCreatedEvent(
            String paymentId,
            Concept concept,
            int productQuantity,
            Payer payer,
            Payee payee,
            Amount amount
    ) {
        this(
                UUID.randomUUID().toString(),
                "PAYMENT_CREATED",
                Instant.now(),
                paymentId,
                concept,
                productQuantity,
                payer,
                payee,
                amount,
                PaymentStatus.PENDING
        );
    }
}
