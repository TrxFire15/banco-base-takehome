package banco.base.test.application.port.in;

import banco.base.test.application.port.in.command.CreatePaymentCommand;
import banco.base.test.domain.model.Payment;

public interface CreatePaymentUseCase {

    Payment execute(CreatePaymentCommand command);
}
