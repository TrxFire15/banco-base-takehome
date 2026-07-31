package banco.base.test.domain.valueobject;

public record Payee(String value) {

    public Payee {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Payee is required");
        }
    }
}
