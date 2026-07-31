package banco.base.test.shared.mapper;

import banco.base.test.application.port.in.command.CreatePaymentCommand;
import banco.base.test.application.port.in.command.UpdatePaymentStatusCommand;
import banco.base.test.domain.model.Payment;
import banco.base.test.shared.dto.request.CreatePaymentRequest;
import banco.base.test.shared.dto.request.UpdatePaymentStatusRequest;
import banco.base.test.shared.dto.response.PaymentResponse;
import banco.base.test.shared.dto.response.PaymentStatusResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public CreatePaymentCommand toCommand(CreatePaymentRequest request) {
        return new CreatePaymentCommand(
                request.concept(),
                request.productQuantity(),
                request.payer(),
                request.payee(),
                request.totalAmount()
        );
    }

    public UpdatePaymentStatusCommand toCommand(String paymentId, UpdatePaymentStatusRequest request) {
        return new UpdatePaymentStatusCommand(paymentId, request.status());
    }

    public PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .concept(payment.getConcept().value())
                .productQuantity(payment.getProductQuantity())
                .payer(payment.getPayer().value())
                .payee(payment.getPayee().value())
                .totalAmount(payment.getAmount().value())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .version(payment.getVersion())
                .build();
    }

    public PaymentStatusResponse toStatusResponse(Payment payment) {
        return PaymentStatusResponse.builder()
                .id(payment.getId())
                .status(payment.getStatus().name())
                .build();
    }
}
