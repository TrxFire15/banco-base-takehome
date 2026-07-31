package banco.base.test.application.service;

import banco.base.test.application.port.in.command.CreatePaymentCommand;
import banco.base.test.application.port.in.command.UpdatePaymentStatusCommand;
import banco.base.test.application.port.out.EventPublisherPort;
import banco.base.test.application.port.out.PaymentRepositoryPort;
import banco.base.test.domain.exception.InvalidStatusTransitionException;
import banco.base.test.domain.exception.PaymentNotFoundException;
import banco.base.test.domain.factory.PaymentFactory;
import banco.base.test.domain.model.Payment;
import banco.base.test.domain.valueobject.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationServiceTest {

    @Mock
    private PaymentRepositoryPort paymentRepository;

    @Mock
    private EventPublisherPort eventPublisher;

    @InjectMocks
    private PaymentApplicationService paymentApplicationService;

    @Test
    void createsPaymentWithPendingStatus() {
        CreatePaymentCommand command = new CreatePaymentCommand(
                "Hardware purchase",
                2,
                "John Doe",
                "Tech Store",
                new BigDecimal("1500.00")
        );
        Payment payment = PaymentFactory.create(
                command.concept(),
                command.productQuantity(),
                command.payer(),
                command.payee(),
                command.amount()
        );

        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        Payment result = paymentApplicationService.execute(command);

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.PENDING);
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void publishesStatusChangedEventOnUpdate() {
        Payment payment = PaymentFactory.create(
                "Service fee",
                1,
                "Jane Doe",
                "Consulting Co",
                new BigDecimal("500.00")
        );

        when(paymentRepository.findById(payment.getId())).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        paymentApplicationService.execute(
                new UpdatePaymentStatusCommand(payment.getId(), PaymentStatus.PROCESSING));

        verify(eventPublisher).publish(any());
    }

    @Test
    void throwsWhenPaymentNotFound() {
        when(paymentRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentApplicationService.execute(
                new UpdatePaymentStatusCommand("missing", PaymentStatus.PROCESSING)))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    @Test
    void rejectsInvalidStatusTransition() {
        Payment payment = PaymentFactory.create(
                "Service fee",
                1,
                "Jane Doe",
                "Consulting Co",
                new BigDecimal("500.00")
        );

        when(paymentRepository.findById(payment.getId())).thenReturn(Optional.of(payment));

        assertThatThrownBy(() -> paymentApplicationService.execute(
                new UpdatePaymentStatusCommand(payment.getId(), PaymentStatus.COMPLETED)))
                .isInstanceOf(InvalidStatusTransitionException.class);

        verify(eventPublisher, never()).publish(any());
    }
}
