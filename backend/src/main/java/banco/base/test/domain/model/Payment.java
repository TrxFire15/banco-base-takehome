package banco.base.test.domain.model;

import banco.base.test.domain.event.DomainEvent;
import banco.base.test.domain.event.PaymentCreatedEvent;
import banco.base.test.domain.event.PaymentStatusChangedEvent;
import banco.base.test.domain.exception.InvalidStatusTransitionException;
import banco.base.test.domain.valueobject.Amount;
import banco.base.test.domain.valueobject.Concept;
import banco.base.test.domain.valueobject.Payee;
import banco.base.test.domain.valueobject.Payer;
import banco.base.test.domain.valueobject.PaymentStatus;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Payment {

    private String id;
    private Concept concept;
    private int productQuantity;
    private Payer payer;
    private Payee payee;
    private Amount amount;
    private PaymentStatus status;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Payment() {
    }

    public static Payment create(
            String id,
            Concept concept,
            int productQuantity,
            Payer payer,
            Payee payee,
            Amount amount
    ) {
        if (productQuantity < 1) {
            throw new IllegalArgumentException("Product quantity must be at least 1");
        }

        Payment payment = new Payment();
        payment.id = id;
        payment.concept = concept;
        payment.productQuantity = productQuantity;
        payment.payer = payer;
        payment.payee = payee;
        payment.amount = amount;
        payment.status = PaymentStatus.PENDING;
        payment.createdAt = Instant.now();
        payment.updatedAt = payment.createdAt;
        payment.registerEvent(new PaymentCreatedEvent(
                id, concept, productQuantity, payer, payee, amount
        ));
        return payment;
    }

    public static Payment restore(
            String id,
            Concept concept,
            int productQuantity,
            Payer payer,
            Payee payee,
            Amount amount,
            PaymentStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version
    ) {
        Payment payment = new Payment();
        payment.id = id;
        payment.concept = concept;
        payment.productQuantity = productQuantity;
        payment.payer = payer;
        payment.payee = payee;
        payment.amount = amount;
        payment.status = status;
        payment.createdAt = createdAt;
        payment.updatedAt = updatedAt;
        payment.version = version;
        return payment;
    }

    public void changeStatus(PaymentStatus newStatus) {
        if (status == newStatus) {
            return;
        }
        if (!status.isValidTransition(newStatus)) {
            throw new InvalidStatusTransitionException(status.name(), newStatus.name());
        }
        PaymentStatus previous = status;
        status = newStatus;
        updatedAt = Instant.now();
        registerEvent(new PaymentStatusChangedEvent(
                id, previous, newStatus, concept, amount, payer, payee
        ));
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    private void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }
}
