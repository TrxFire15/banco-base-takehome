package banco.base.test.domain.exception;

public class PaymentNotFoundException extends PaymentException {

    public PaymentNotFoundException(String id) {
        super("Payment not found: " + id);
    }
}
