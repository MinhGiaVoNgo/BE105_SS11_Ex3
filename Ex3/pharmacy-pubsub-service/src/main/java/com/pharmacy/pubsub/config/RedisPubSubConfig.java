package com.pharmacy.pubsub.config;

import com.pharmacy.pubsub.subscriber.BranchDashboardSubscriber;
import com.pharmacy.pubsub.subscriber.PharmacyAlertSubscriber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisPubSubConfig {

    @Value("${app.redis.channel.pharmacy-alerts:pharmacy-alerts}")
    private String pharmacyAlertsChannel;

    @Bean
    public ChannelTopic pharmacyAlertsTopic() {
        return new ChannelTopic(pharmacyAlertsChannel);
    }

    @Bean
    @ConditionalOnProperty(name = "app.redis.listener.enabled", havingValue = "true", matchIfMissing = true)
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            ChannelTopic pharmacyAlertsTopic,
            PharmacyAlertSubscriber pharmacyAlertSubscriber,
            BranchDashboardSubscriber branchDashboardSubscriber) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(pharmacyAlertSubscriber, pharmacyAlertsTopic);
        container.addMessageListener(branchDashboardSubscriber, pharmacyAlertsTopic);
        return container;
    }
}
