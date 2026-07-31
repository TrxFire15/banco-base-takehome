package banco.base.test.infrastructure.adapter.out.persistence;

import banco.base.test.application.port.in.query.PageResult;
import banco.base.test.application.port.out.PaymentRepositoryPort;
import banco.base.test.domain.model.Payment;
import banco.base.test.domain.valueobject.Amount;
import banco.base.test.domain.valueobject.Concept;
import banco.base.test.domain.valueobject.Payee;
import banco.base.test.domain.valueobject.Payer;
import banco.base.test.domain.valueobject.PaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final PaymentMongoRepository mongoRepository;

    @Override
    public Payment save(Payment payment) {
        PaymentDocument document = toDocument(payment);
        PaymentDocument saved = mongoRepository.save(document);
        return toDomain(saved);
    }

    @Override
    public Optional<Payment> findById(String id) {
        return mongoRepository.findById(id).map(this::toDomain);
    }

    @Override
    public PageResult<Payment> findPage(int page, int size, PaymentStatus status) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<PaymentDocument> result = status == null
                ? mongoRepository.findAll(pageRequest)
                : mongoRepository.findByStatus(status, pageRequest);

        return new PageResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private PaymentDocument toDocument(Payment payment) {
        return PaymentDocument.builder()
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

    private Payment toDomain(PaymentDocument document) {
        return Payment.restore(
                document.getId(),
                new Concept(document.getConcept()),
                document.getProductQuantity(),
                new Payer(document.getPayer()),
                new Payee(document.getPayee()),
                new Amount(document.getTotalAmount()),
                document.getStatus(),
                document.getCreatedAt(),
                document.getUpdatedAt(),
                document.getVersion()
        );
    }
}
