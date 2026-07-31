package banco.base.test.infrastructure.adapter.in.web;

import banco.base.test.application.port.in.CreatePaymentUseCase;
import banco.base.test.application.port.in.GetPaymentUseCase;
import banco.base.test.application.port.in.UpdatePaymentStatusUseCase;
import banco.base.test.application.port.in.query.PageResult;
import banco.base.test.application.port.in.query.PaymentPageQuery;
import banco.base.test.application.port.in.query.GetPaymentQuery;
import banco.base.test.domain.exception.PaymentNotFoundException;
import banco.base.test.domain.model.Payment;
import banco.base.test.domain.valueobject.PaymentStatus;
import banco.base.test.shared.dto.request.CreatePaymentRequest;
import banco.base.test.shared.dto.request.UpdatePaymentStatusRequest;
import banco.base.test.shared.dto.response.PageResponse;
import banco.base.test.shared.dto.response.PaymentResponse;
import banco.base.test.shared.dto.response.PaymentStatusResponse;
import banco.base.test.shared.mapper.PaymentMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment lifecycle operations")
public class PaymentController {

    private static final int MAX_PAGE_SIZE = 100;

    private final CreatePaymentUseCase createPaymentUseCase;
    private final GetPaymentUseCase getPaymentUseCase;
    private final UpdatePaymentStatusUseCase updatePaymentStatusUseCase;
    private final PaymentMapper paymentMapper;

    @PostMapping
    @Operation(summary = "Create a payment")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        Payment payment = createPaymentUseCase.execute(paymentMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentMapper.toResponse(payment));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by id")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable String id) {
        Payment payment = getPaymentUseCase.findById(new GetPaymentQuery(id))
                .orElseThrow(() -> new PaymentNotFoundException(id));
        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get payment status")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(@PathVariable String id) {
        Payment payment = getPaymentUseCase.findById(new GetPaymentQuery(id))
                .orElseThrow(() -> new PaymentNotFoundException(id));
        return ResponseEntity.ok(paymentMapper.toStatusResponse(payment));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update payment status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status transition"),
            @ApiResponse(responseCode = "404", description = "Payment not found"),
            @ApiResponse(responseCode = "409", description = "Concurrent update conflict")
    })
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdatePaymentStatusRequest request
    ) {
        Payment payment = updatePaymentStatusUseCase.execute(paymentMapper.toCommand(id, request));
        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    }

    @GetMapping
    @Operation(summary = "List payments")
    public ResponseEntity<PageResponse<PaymentResponse>> listPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) PaymentStatus status
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Size must be between 1 and " + MAX_PAGE_SIZE);
        }
        PageResult<Payment> result = getPaymentUseCase.findPage(new PaymentPageQuery(page, size, status));
        PageResponse<PaymentResponse> response = PageResponse.<PaymentResponse>builder()
                .content(result.content().stream().map(paymentMapper::toResponse).toList())
                .page(result.page())
                .size(result.size())
                .totalElements(result.totalElements())
                .totalPages(result.totalPages())
                .build();
        return ResponseEntity.ok(response);
    }
}
