package banco.base.test.infrastructure.adapter.in.web;

import banco.base.test.application.port.in.CreatePaymentUseCase;
import banco.base.test.application.port.in.GetPaymentUseCase;
import banco.base.test.application.port.in.UpdatePaymentStatusUseCase;
import banco.base.test.domain.factory.PaymentFactory;
import banco.base.test.domain.model.Payment;
import banco.base.test.domain.valueobject.PaymentStatus;
import banco.base.test.shared.dto.response.PaymentResponse;
import banco.base.test.shared.dto.response.PaymentStatusResponse;
import banco.base.test.shared.mapper.PaymentMapper;
import banco.base.test.infrastructure.adapter.in.security.JwtAuthenticationFilter;
import banco.base.test.shared.messages.MessageCatalog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(MessageCatalog.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CreatePaymentUseCase createPaymentUseCase;

    @MockBean
    private GetPaymentUseCase getPaymentUseCase;

    @MockBean
    private UpdatePaymentStatusUseCase updatePaymentStatusUseCase;

    @MockBean
    private PaymentMapper paymentMapper;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void createsPayment() throws Exception {
        Payment payment = PaymentFactory.create(
                "Hardware purchase",
                1,
                "John Doe",
                "Tech Store",
                new BigDecimal("500.00")
        );

        when(createPaymentUseCase.execute(any())).thenReturn(payment);
        when(paymentMapper.toResponse(payment)).thenReturn(
                PaymentResponse.builder()
                        .id(payment.getId())
                        .status(PaymentStatus.PENDING)
                        .build()
        );

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "concept": "Hardware purchase",
                                  "productQuantity": 1,
                                  "payer": "John Doe",
                                  "payee": "Tech Store",
                                  "totalAmount": 500.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void returnsPaymentStatus() throws Exception {
        Payment payment = PaymentFactory.create(
                "Hardware purchase",
                1,
                "John Doe",
                "Tech Store",
                new BigDecimal("500.00")
        );

        when(getPaymentUseCase.findById(any())).thenReturn(Optional.of(payment));
        when(paymentMapper.toStatusResponse(payment)).thenReturn(
                PaymentStatusResponse.builder()
                        .id(payment.getId())
                        .status("PENDING")
                        .build()
        );

        mockMvc.perform(get("/api/payments/{id}/status", payment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void updatesPaymentStatus() throws Exception {
        Payment payment = PaymentFactory.create(
                "Hardware purchase",
                1,
                "John Doe",
                "Tech Store",
                new BigDecimal("500.00")
        );
        payment.changeStatus(PaymentStatus.PROCESSING);

        when(updatePaymentStatusUseCase.execute(any())).thenReturn(payment);
        when(paymentMapper.toResponse(payment)).thenReturn(
                PaymentResponse.builder()
                        .id(payment.getId())
                        .status(PaymentStatus.PROCESSING)
                        .build()
        );

        mockMvc.perform(patch("/api/payments/{id}/status", payment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "PROCESSING"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSING"));
    }
}
