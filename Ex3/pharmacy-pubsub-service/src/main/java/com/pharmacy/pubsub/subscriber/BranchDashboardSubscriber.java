package com.pharmacy.pubsub.subscriber;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.pubsub.dto.PharmacyAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class BranchDashboardSubscriber implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(BranchDashboardSubscriber.class);

    private final ObjectMapper objectMapper;
    private final List<PharmacyAlert> receivedAlerts = new CopyOnWriteArrayList<>();

    public BranchDashboardSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel(), StandardCharsets.UTF_8);
        String rawJson = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            PharmacyAlert alert = objectMapper.readValue(rawJson, PharmacyAlert.class);
            receivedAlerts.add(alert);
            System.out.printf("[Dashboard Chi nhánh - Subscriber] Nhận thông báo từ channel '%s': type=%s | message=%s%n",
                    channel, alert.getType(), alert.getMessage());
            log.info("[Dashboard Chi nhánh] Cập nhật thời gian thực: {}", alert);
        } catch (Exception e) {
            log.error("Lỗi phân tích JSON tại Dashboard Chi nhánh: {}", rawJson, e);
        }
    }

    public List<PharmacyAlert> getReceivedAlerts() {
        return Collections.unmodifiableList(receivedAlerts);
    }

    public void clearReceivedAlerts() {
        receivedAlerts.clear();
    }
}
