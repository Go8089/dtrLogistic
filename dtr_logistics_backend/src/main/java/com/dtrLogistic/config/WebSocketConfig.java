package com.dtrLogistic.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final TrackingWebSocketInterceptor trackingWebSocketInterceptor;
    private final TrackingWebSocketAuthInterceptor
        trackingWebSocketAuthInterceptor;
    public WebSocketConfig(
        TrackingWebSocketInterceptor trackingWebSocketInterceptor, TrackingWebSocketAuthInterceptor trackingWebSocketAuthInterceptor) {
    this.trackingWebSocketInterceptor =
            trackingWebSocketInterceptor;
            this.trackingWebSocketAuthInterceptor = trackingWebSocketAuthInterceptor;
}
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/tracking")
                .setAllowedOriginPatterns("*");
    }

@Override
public void configureClientInboundChannel(
        ChannelRegistration registration) {

    registration.interceptors(
            trackingWebSocketAuthInterceptor,
            trackingWebSocketInterceptor
    );
}
}