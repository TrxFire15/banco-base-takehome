package banco.base.test.infrastructure.adapter.out.messaging;

import banco.base.test.infrastructure.adapter.out.persistence.ProcessedEventDocument;
import banco.base.test.infrastructure.adapter.out.persistence.ProcessedEventMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class IdempotentEventHandler {

    private final ProcessedEventMongoRepository processedEventRepository;

    public boolean isProcessed(String eventId, String consumerName) {
        return processedEventRepository.existsByEventIdAndConsumerName(eventId, consumerName);
    }

    public void markProcessed(String eventId, String consumerName) {
        processedEventRepository.save(ProcessedEventDocument.builder()
                .id(eventId + ":" + consumerName)
                .eventId(eventId)
                .consumerName(consumerName)
                .processedAt(Instant.now())
                .build());
    }
}
