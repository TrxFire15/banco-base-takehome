package banco.base.test.application.port.out;

import banco.base.test.application.port.in.query.PageResult;
import banco.base.test.domain.model.Payment;
import banco.base.test.domain.valueobject.PaymentStatus;

import java.util.Optional;

public interface PaymentRepositoryPort {

    Payment save(Payment payment);

    Optional<Payment> findById(String id);

    PageResult<Payment> findPage(int page, int size, PaymentStatus status);
}
