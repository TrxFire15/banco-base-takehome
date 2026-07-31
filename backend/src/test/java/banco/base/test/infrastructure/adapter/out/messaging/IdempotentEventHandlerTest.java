package banco.base.test.infrastructure.adapter.out.messaging;

import banco.base.test.infrastructure.adapter.out.persistence.ProcessedEventDocument;
import banco.base.test.infrastructure.adapter.out.persistence.ProcessedEventMongoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdempotentEventHandlerTest {

    @Mock
    private ProcessedEventMongoRepository processedEventRepository;

    @InjectMocks
    private IdempotentEventHandler idempotentEventHandler;

    @Test
    void marksSameEventForDifferentConsumersIndependently() {
        String eventId = "event-123";

        idempotentEventHandler.markProcessed(eventId, "payment-notification");
        idempotentEventHandler.markProcessed(eventId, "payment-audit");

        ArgumentCaptor<ProcessedEventDocument> captor = ArgumentCaptor.forClass(ProcessedEventDocument.class);
        verify(processedEventRepository, org.mockito.Mockito.times(2)).save(captor.capture());

        assertThat(captor.getAllValues())
                .extracting(ProcessedEventDocument::getId)
                .containsExactly(
                        "event-123:payment-notification",
                        "event-123:payment-audit"
                );
    }

    @Test
    void checksProcessedStateByEventAndConsumer() {
        when(processedEventRepository.existsByEventIdAndConsumerName("event-123", "payment-audit"))
                .thenReturn(true);

        assertThat(idempotentEventHandler.isProcessed("event-123", "payment-audit")).isTrue();
    }
}
