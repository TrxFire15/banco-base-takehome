package banco.base.test.infrastructure.adapter.out.messaging;

import banco.base.test.application.port.out.EventPublisherPort;
import banco.base.test.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventPublisherAdapter implements EventPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    @Value("${payment.rabbitmq.exchange}")
    private String exchange;

    @Value("${payment.rabbitmq.routing-key}")
    private String routingKey;

    @Override
    public void publish(DomainEvent event) {
        log.info("Publishing event {} for payment flow", event.eventType());
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }
}
