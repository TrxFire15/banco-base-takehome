package banco.base.test.shared.messages;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class MessageCatalog {

    private final JsonNode root;

    public MessageCatalog(ObjectMapper objectMapper) throws IOException {
        try (InputStream inputStream = new ClassPathResource("messages.json").getInputStream()) {
            this.root = objectMapper.readTree(inputStream);
        }
    }

    public String get(String section, String key) {
        JsonNode node = root.path(section).path(key);
        return node.isMissingNode() ? key : node.asText();
    }
}
