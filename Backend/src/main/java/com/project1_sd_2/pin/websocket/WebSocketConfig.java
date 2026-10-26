package com.project1_sd_2.pin.websocket;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 *
 * What happens here is that the serverendpoint -- in this case it is
 * the /chat endpoint handler is registered with SPRING
 * so that requests to ws:// will be honored.
 */
@Configuration  // Tells SpringBoot "this class contains config instructions that should be processed on start up"
public class WebSocketConfig {
    @Bean   // Tells Spring "Execute this method and register the object it returns as an object managed by Sping"
    public ServerEndpointExporter serverEndpointExporter(){
        return new ServerEndpointExporter();
    }
    // ServiceEndpointExporter searches Spring-managed classes for WebSocket endpoints annotated with @ServerEndpoint
        // Registers them with the embedded WebSocket server

}