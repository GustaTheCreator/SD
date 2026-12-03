package com.example.servingwebcontent;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration class for setting up WebSocket message broker.
 * This class implements {@link WebSocketMessageBrokerConfigurer} to configure
 * WebSocket messaging with STOMP (Simple Text Oriented Messaging Protocol).
 * 
 * <p>
 * The {@link Configuration} annotation indicates that this class contains
 * configuration beans.
 * The {@link EnableWebSocketMessageBroker} annotation enables WebSocket message
 * handling, backed by a message broker.
 * </p>
 * 
 * <p>
 * This configuration enables a simple in-memory message broker with the
 * destination prefix "/topic" and designates the "/app" prefix for messages
 * bound for {@link org.springframework.messaging.handler.annotation.MessageMapping}-annotated methods.
 * It also registers a WebSocket endpoint at "/ws" with SockJS fallback options.
 * </p>
 * 
 * @see WebSocketMessageBrokerConfigurer
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configures the message broker.
     * 
     * <p>
     * This method enables a simple in-memory broker with the destination prefix
     * "/topic". It also sets the application destination prefix to "/app",
     * which is used for messages that are bound for methods annotated with
     * {@link org.springframework.messaging.handler.annotation.MessageMapping}.
     * </p>
     * 
     * @param config the {@link MessageBrokerRegistry} to configure
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Registers STOMP endpoints.
     * 
     * <p>
     * This method registers the "/ws" endpoint, enabling SockJS fallback options
     * so that alternate transports can be used if WebSocket is not available.
     * </p>
     * 
     * @param registry the {@link StompEndpointRegistry} to register endpoints with
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws");
        registry.addEndpoint("/ws").withSockJS();
    }
}
