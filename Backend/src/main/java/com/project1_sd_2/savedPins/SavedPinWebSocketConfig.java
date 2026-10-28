package com.project1_sd_2.savedPins;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;



/** STOMP WebSocket endpoint used by the Saved Pins notification service. */
@Configuration
@EnableWebSocketMessageBroker
public class SavedPinWebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
   // public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Android STOMP client connects to ws://SERVER:8080/ws-saved-pins
       // registry.addEndpoint("/ws-saved-pins")
      
public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry.addEndpoint("/ws-saved-pins").setAllowedOriginPatterns("*");  
    }
}