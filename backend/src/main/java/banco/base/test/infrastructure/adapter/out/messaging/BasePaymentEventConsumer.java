package banco.base.test.infrastructure.adapter.out.messaging;

import banco.base.test.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public abstract class BasePaymentEventConsumer<T extends DomainEvent> {

    private final IdempotentEventHandler idempotentEventHandler;

    protected void handle(T event) {
        String consumerName = consumerName();
        if (idempotentEventHandler.isProcessed(event.eventId(), consumerName)) {
            log.warn("Skipping duplicate event {} for consumer {}", event.eventId(), consumerName);
            return;
        }

        try {
            processEvent(event);
            idempotentEventHandler.markProcessed(event.eventId(), consumerName);
        } catch (Exception exception) {
            log.error("Failed to process event {} for consumer {}", event.eventId(), consumerName, exception);
            throw exception;
        }
    }

    protected abstract String consumerName();

    protected abstract void processEvent(T event);
}
