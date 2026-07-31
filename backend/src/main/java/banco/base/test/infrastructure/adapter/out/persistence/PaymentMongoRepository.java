package banco.base.test.infrastructure.adapter.out.persistence;

import banco.base.test.domain.valueobject.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PaymentMongoRepository extends MongoRepository<PaymentDocument, String> {

    Page<PaymentDocument> findByStatus(PaymentStatus status, Pageable pageable);
}
