package banco.base.test.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${payment.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${payment.rabbitmq.routing-key}")
    private String routingKey;

    @Value("${payment.rabbitmq.notification-queue}")
    private String notificationQueueName;

    @Value("${payment.rabbitmq.audit-queue}")
    private String auditQueueName;

    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(notificationQueueName, true);
    }

    @Bean
    public Queue auditQueue() {
        return new Queue(auditQueueName, true);
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange paymentExchange) {
        return BindingBuilder.bind(notificationQueue).to(paymentExchange).with(routingKey);
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, TopicExchange paymentExchange) {
        return BindingBuilder.bind(auditQueue).to(paymentExchange).with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
