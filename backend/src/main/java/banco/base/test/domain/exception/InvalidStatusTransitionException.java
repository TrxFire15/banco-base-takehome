package banco.base.test.domain.exception;

public class InvalidStatusTransitionException extends PaymentException {

    public InvalidStatusTransitionException(String current, String target) {
        super("Invalid status transition: " + current + " -> " + target);
    }
}
