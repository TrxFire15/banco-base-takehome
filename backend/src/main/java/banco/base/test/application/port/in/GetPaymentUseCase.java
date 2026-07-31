package banco.base.test.application.port.in;

import banco.base.test.application.port.in.query.GetPaymentQuery;
import banco.base.test.application.port.in.query.PageResult;
import banco.base.test.application.port.in.query.PaymentPageQuery;
import banco.base.test.domain.model.Payment;

import java.util.Optional;

public interface GetPaymentUseCase {

    Optional<Payment> findById(GetPaymentQuery query);

    PageResult<Payment> findPage(PaymentPageQuery query);
}
