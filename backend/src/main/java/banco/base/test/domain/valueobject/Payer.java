package banco.base.test.domain.valueobject;

public record Payer(String value) {

    public Payer {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Payer is required");
        }
    }
}
