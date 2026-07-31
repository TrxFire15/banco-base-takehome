package banco.base.test.domain.event;

import banco.base.test.domain.valueobject.Amount;
import banco.base.test.domain.valueobject.Concept;
import banco.base.test.domain.valueobject.Payee;
import banco.base.test.domain.valueobject.Payer;
import banco.base.test.domain.valueobject.PaymentStatus;

import java.time.Instant;
import java.util.UUID;

public record PaymentStatusChangedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String paymentId,
        PaymentStatus previousStatus,
        PaymentStatus newStatus,
        Concept concept,
        Amount amount,
        Payer payer,
        Payee payee
) implements DomainEvent {

    public PaymentStatusChangedEvent(
            String paymentId,
            PaymentStatus previousStatus,
            PaymentStatus newStatus,
            Concept concept,
            Amount amount,
            Payer payer,
            Payee payee
    ) {
        this(
                UUID.randomUUID().toString(),
                "PAYMENT_STATUS_CHANGED",
                Instant.now(),
                paymentId,
                previousStatus,
                newStatus,
                concept,
                amount,
                payer,
                payee
        );
    }
}
