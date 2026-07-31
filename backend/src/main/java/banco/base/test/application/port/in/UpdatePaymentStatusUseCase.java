package banco.base.test.application.port.in;

import banco.base.test.application.port.in.command.UpdatePaymentStatusCommand;
import banco.base.test.domain.model.Payment;

public interface UpdatePaymentStatusUseCase {

    Payment execute(UpdatePaymentStatusCommand command);
}
