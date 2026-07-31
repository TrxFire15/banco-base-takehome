package banco.base.test.infrastructure.adapter.out.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProcessedEventMongoRepository extends MongoRepository<ProcessedEventDocument, String> {

    boolean existsByEventIdAndConsumerName(String eventId, String consumerName);
}
