package banco.base.test.infrastructure.adapter.out.messaging;

import banco.base.test.domain.event.PaymentStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PaymentAuditConsumer extends BasePaymentEventConsumer<PaymentStatusChangedEvent> {

    public PaymentAuditConsumer(IdempotentEventHandler idempotentEventHandler) {
        super(idempotentEventHandler);
    }

    @RabbitListener(queues = "${payment.rabbitmq.audit-queue}")
    public void consume(PaymentStatusChangedEvent event) {
        handle(event);
    }

    @Override
    protected String consumerName() {
        return "payment-audit";
    }

    @Override
    protected void processEvent(PaymentStatusChangedEvent event) {
        log.info(
                "Audit eventId={} paymentId={} transition={} -> {}",
                event.eventId(),
                event.paymentId(),
                event.previousStatus(),
                event.newStatus()
        );
    }
}
