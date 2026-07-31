package banco.base.test.application.port.out;

import banco.base.test.domain.event.DomainEvent;

public interface EventPublisherPort {

    void publish(DomainEvent event);
}
