package banco.base.test.infrastructure.adapter.in.security;

import banco.base.test.application.port.out.UserRepositoryPort;
import banco.base.test.shared.dto.request.LoginRequest;
import banco.base.test.shared.dto.response.AuthResponse;
import banco.base.test.shared.messages.MessageCatalog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MessageCatalog messageCatalog;

    public AuthResponse login(LoginRequest request) {
        UserRepositoryPort.UserAuthRecord user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException(
                        messageCatalog.get("errors", "invalid_credentials")));

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new BadCredentialsException(messageCatalog.get("errors", "invalid_credentials"));
        }

        String token = jwtService.generateToken(user.username(), user.role());
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .build();
    }
}
