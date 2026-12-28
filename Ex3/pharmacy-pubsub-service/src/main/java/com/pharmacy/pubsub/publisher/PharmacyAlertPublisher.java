package com.pharmacy.pubsub.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.pubsub.dto.PharmacyAlert;
import com.pharmacy.pubsub.dto.StockImportRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;

@Service
public class PharmacyAlertPublisher {

    private static final Logger log = LoggerFactory.getLogger(PharmacyAlertPublisher.class);

    private final StringRedisTemplate stringRedisTemplate;
    private final ChannelTopic pharmacyAlertsTopic;
    private final ObjectMapper objectMapper;

    public PharmacyAlertPublisher(StringRedisTemplate stringRedisTemplate,
                                  ChannelTopic pharmacyAlertsTopic,
                                  ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.pharmacyAlertsTopic = pharmacyAlertsTopic;
        this.objectMapper = objectMapper;
    }

    public PharmacyAlert publishImportSuccess(StockImportRequest request) {
        String message = String.format("Đã nhập %d hộp %s", request.getQuantity(), request.getMedicineName());
        PharmacyAlert alert = new PharmacyAlert("IMPORT", message);
        publishAlert(alert);
        return alert;
    }

    public void publishAlert(PharmacyAlert alert) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(alert);
            stringRedisTemplate.convertAndSend(pharmacyAlertsTopic.getTopic(), jsonPayload);
            log.info("[Publisher] Đã phát sự kiện lên channel '{}': {}", pharmacyAlertsTopic.getTopic(), jsonPayload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Không thể chuyển đổi PharmacyAlert sang JSON", e);
        }
    }
}
