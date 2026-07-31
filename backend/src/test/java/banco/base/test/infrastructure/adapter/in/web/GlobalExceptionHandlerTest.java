package banco.base.test.infrastructure.adapter.in.web;

import banco.base.test.shared.messages.MessageCatalog;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() throws Exception {
        handler = new GlobalExceptionHandler(new MessageCatalog(new ObjectMapper()));
    }

    @Test
    void mapsIllegalArgumentToBadRequest() {
        ResponseEntity<?> response = handler.handleIllegalArgument(
                new IllegalArgumentException("Size must be between 1 and 100")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).hasFieldOrPropertyWithValue("message", "Size must be between 1 and 100");
    }
}
