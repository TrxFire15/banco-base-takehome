package banco.base.test.domain.valueobject;

public record Concept(String value) {

    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 100;

    public Concept {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Concept is required");
        }
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Concept must be between 3 and 100 characters");
        }
    }
}
