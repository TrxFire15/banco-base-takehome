package banco.base.test.infrastructure.adapter.out.messaging;

import banco.base.test.domain.event.PaymentStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PaymentNotificationConsumer extends BasePaymentEventConsumer<PaymentStatusChangedEvent> {

    public PaymentNotificationConsumer(IdempotentEventHandler idempotentEventHandler) {
        super(idempotentEventHandler);
    }

    @RabbitListener(queues = "${payment.rabbitmq.notification-queue}")
    public void consume(PaymentStatusChangedEvent event) {
        handle(event);
    }

    @Override
    protected String consumerName() {
        return "payment-notification";
    }

    @Override
    protected void processEvent(PaymentStatusChangedEvent event) {
        log.info(
                "Notification sent for payment {} status {} -> {}",
                event.paymentId(),
                event.previousStatus(),
                event.newStatus()
        );
    }
}
