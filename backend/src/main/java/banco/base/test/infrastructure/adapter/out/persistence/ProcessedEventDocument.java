package banco.base.test.infrastructure.adapter.out.persistence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "processed_events")
@CompoundIndex(name = "event_consumer_unique", def = "{'eventId': 1, 'consumerName': 1}", unique = true)
public class ProcessedEventDocument {

    @Id
    private String id;

    private String eventId;

    private String consumerName;

    private Instant processedAt;
}
