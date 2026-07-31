package banco.base.test.shared.dto.response;

import lombok.Builder;

@Builder
public record AuthResponse(
        String token,
        String type,
        long expiresIn
) {
}
