package com.empresa.consensus.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_BULLY = "consensus.bully";
    public static final String EXCHANGE_VOTING = "consensus.voting";
    public static final String QUEUE_PREFIX = "consensus.node.";
    public static final String QUEUE_BROADCAST = "consensus.broadcast";

    @Value("${consenso.node-id:1}")
    private int nodeId;

    @Value("${consenso.total-nodes:7}")
    private int totalNodes;

    @Bean
    public TopicExchange bullyExchange() {
        return new TopicExchange(EXCHANGE_BULLY, true, false);
    }

    @Bean
    public TopicExchange votingExchange() {
        return new TopicExchange(EXCHANGE_VOTING, true, false);
    }

    @Bean
    public Queue nodeQueue() {
        return QueueBuilder.durable(QUEUE_PREFIX + nodeId).build();
    }

    @Bean
    public Queue broadcastQueue() {
        return QueueBuilder.durable(QUEUE_BROADCAST).build();
    }

    @Bean
    public Binding nodeBinding(Queue nodeQueue, TopicExchange bullyExchange) {
        return BindingBuilder.bind(nodeQueue).to(bullyExchange).with("node." + nodeId);
    }

    @Bean
    public Binding broadcastBinding(Queue nodeQueue, TopicExchange bullyExchange) {
        return BindingBuilder.bind(nodeQueue).to(bullyExchange).with("broadcast");
    }

    @Bean
    public Binding votingBinding(Queue nodeQueue, TopicExchange votingExchange) {
        return BindingBuilder.bind(nodeQueue).to(votingExchange).with("vote.#");
    }

    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(com.fasterxml.jackson.databind.SerializationFeature.WRITE_ENUMS_USING_TO_STRING, true);
        mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.READ_ENUMS_USING_TO_STRING, true);
        // No usar default typing para evitar headers __TypeId__
        
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(mapper);
        converter.setCreateMessageIds(false);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}