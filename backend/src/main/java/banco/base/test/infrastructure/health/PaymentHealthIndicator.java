package banco.base.test.infrastructure.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentHealthIndicator implements HealthIndicator {

    private static final String PING_COMMAND = "{ping: 1}";

    private final MongoTemplate mongoTemplate;
    private final RabbitTemplate rabbitTemplate;

    @Override
    public Health health() {
        Map<String, Object> details = new LinkedHashMap<>();
        boolean healthy = true;

        Health mongoHealth = checkMongoDb();
        details.put("mongodb", mongoHealth.getDetails());
        if (!mongoHealth.getStatus().equals(Status.UP)) {
            healthy = false;
        }

        Health rabbitHealth = checkRabbitMq();
        details.put("rabbitmq", rabbitHealth.getDetails());
        if (!rabbitHealth.getStatus().equals(Status.UP)) {
            healthy = false;
        }

        details.put("timestamp", Instant.now().toString());
        return healthy ? Health.up().withDetails(details).build() : Health.down().withDetails(details).build();
    }

    private Health checkMongoDb() {
        try {
            Instant start = Instant.now();
            mongoTemplate.executeCommand(PING_COMMAND);
            long responseTime = Duration.between(start, Instant.now()).toMillis();

            return Health.up()
                    .withDetail("status", "UP")
                    .withDetail("responseTimeMs", responseTime)
                    .build();
        } catch (Exception exception) {
            log.error("MongoDB health check failed", exception);
            return Health.down().withDetail("error", exception.getMessage()).build();
        }
    }

    private Health checkRabbitMq() {
        try {
            Instant start = Instant.now();
            rabbitTemplate.execute(channel -> {
                channel.getConnection();
                return null;
            });
            long responseTime = Duration.between(start, Instant.now()).toMillis();

            return Health.up()
                    .withDetail("status", "UP")
                    .withDetail("responseTimeMs", responseTime)
                    .build();
        } catch (Exception exception) {
            log.error("RabbitMQ health check failed", exception);
            return Health.down().withDetail("error", exception.getMessage()).build();
        }
    }
}
