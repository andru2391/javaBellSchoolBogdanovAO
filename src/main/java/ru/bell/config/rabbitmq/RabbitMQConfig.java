package ru.bell.config.rabbitmq;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.car.queue}")
    private String carQueue;

    @Value("${rabbitmq.client.queue}")
    private String clientQueue;

    @Value("${rabbitmq.contract.queue}")
    private String contractQueue;

    @Value("${rabbitmq.payment.queue}")
    private String paymentQueue;

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue carQueue() {
        return new Queue(carQueue, true);
    }

    @Bean
    public Queue clientQueue() {
        return new Queue(clientQueue, true);
    }

    @Bean
    public Queue contractQueue() {
        return new Queue(contractQueue, true);
    }

    @Bean
    public Queue paymentQueue() {
        return new Queue(paymentQueue, true);
    }

    @Bean
    public Binding carBinding(Queue carQueue, TopicExchange exchange) {
        return BindingBuilder.bind(carQueue).to(exchange).with("car.*");
    }

    @Bean
    public Binding clientBinding(Queue clientQueue, TopicExchange exchange) {
        return BindingBuilder.bind(clientQueue).to(exchange).with("client.*");
    }

    @Bean
    public Binding contractBinding(Queue contractQueue, TopicExchange exchange) {
        return BindingBuilder.bind(contractQueue).to(exchange).with("contract.*");
    }

    @Bean
    public Binding paymentBinding(Queue paymentQueue, TopicExchange exchange) {
        return BindingBuilder.bind(paymentQueue).to(exchange).with("payment.*");
    }

    @Bean
    public Jackson2JsonMessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter());
        return factory;
    }
}