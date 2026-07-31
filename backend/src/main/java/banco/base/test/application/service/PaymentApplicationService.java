package banco.base.test.application.service;

import banco.base.test.application.port.in.CreatePaymentUseCase;
import banco.base.test.application.port.in.GetPaymentUseCase;
import banco.base.test.application.port.in.UpdatePaymentStatusUseCase;
import banco.base.test.application.port.in.command.CreatePaymentCommand;
import banco.base.test.application.port.in.command.UpdatePaymentStatusCommand;
import banco.base.test.application.port.in.query.GetPaymentQuery;
import banco.base.test.application.port.in.query.PageResult;
import banco.base.test.application.port.in.query.PaymentPageQuery;
import banco.base.test.application.port.out.EventPublisherPort;
import banco.base.test.application.port.out.PaymentRepositoryPort;
import banco.base.test.domain.event.PaymentStatusChangedEvent;
import banco.base.test.domain.exception.PaymentNotFoundException;
import banco.base.test.domain.factory.PaymentFactory;
import banco.base.test.domain.model.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentApplicationService implements
        CreatePaymentUseCase,
        GetPaymentUseCase,
        UpdatePaymentStatusUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final EventPublisherPort eventPublisher;

    @Override
    public Payment execute(CreatePaymentCommand command) {
        log.info("Creating payment for payer {}", command.payer());
        Payment payment = PaymentFactory.create(
                command.concept(),
                command.productQuantity(),
                command.payer(),
                command.payee(),
                command.amount()
        );
        Payment saved = paymentRepository.save(payment);
        saved.pullDomainEvents();
        log.debug("Payment created with id {}", saved.getId());
        return saved;
    }

    @Override
    public Optional<Payment> findById(GetPaymentQuery query) {
        return paymentRepository.findById(query.paymentId());
    }

    @Override
    public PageResult<Payment> findPage(PaymentPageQuery query) {
        return paymentRepository.findPage(query.page(), query.size(), query.status());
    }

    @Override
    public Payment execute(UpdatePaymentStatusCommand command) {
        log.info("Updating payment {} to status {}", command.paymentId(), command.status());
        Payment payment = paymentRepository.findById(command.paymentId())
                .orElseThrow(() -> new PaymentNotFoundException(command.paymentId()));

        payment.changeStatus(command.status());
        Payment updated = paymentRepository.save(payment);
        publishEvents(updated);
        log.debug("Payment {} updated to status {}", updated.getId(), updated.getStatus());
        return updated;
    }

    private void publishEvents(Payment payment) {
        payment.pullDomainEvents().stream()
                .filter(PaymentStatusChangedEvent.class::isInstance)
                .forEach(eventPublisher::publish);
    }
}
