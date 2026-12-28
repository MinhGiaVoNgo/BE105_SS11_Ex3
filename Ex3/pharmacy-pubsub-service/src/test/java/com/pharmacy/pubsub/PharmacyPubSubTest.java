package com.pharmacy.pubsub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.pubsub.dto.StockImportRequest;
import com.pharmacy.pubsub.subscriber.BranchDashboardSubscriber;
import com.pharmacy.pubsub.subscriber.PharmacyAlertSubscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.connection.DefaultMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.redis.listener.enabled=false"
})
@AutoConfigureMockMvc
class PharmacyPubSubTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PharmacyAlertSubscriber centralSubscriber;

    @Autowired
    private BranchDashboardSubscriber branchSubscriber;

    @MockBean
    private StringRedisTemplate stringRedisTemplate;

    @BeforeEach
    void setUp() {
        centralSubscriber.clearReceivedAlerts();
        branchSubscriber.clearReceivedAlerts();
    }

    @Test
    void importPublishesJsonMessageAndFanOutsToAllSubscribers() throws Exception {
        doAnswer(invocation -> {
            String channel = invocation.getArgument(0, String.class);
            String body = invocation.getArgument(1, String.class);
            DefaultMessage message = new DefaultMessage(
                    channel.getBytes(StandardCharsets.UTF_8),
                    body.getBytes(StandardCharsets.UTF_8));
            centralSubscriber.onMessage(message, null);
            branchSubscriber.onMessage(message, null);
            return null;
        }).when(stringRedisTemplate).convertAndSend(eq("pharmacy-alerts"), anyString());

        StockImportRequest request = new StockImportRequest("Panadol", 100);
        mockMvc.perform(post("/api/v1/pharmacy/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channel").value("pharmacy-alerts"))
                .andExpect(jsonPath("$.payload.type").value("IMPORT"))
                .andExpect(jsonPath("$.payload.message").value("Đã nhập 100 hộp Panadol"));

        String expectedJson = "{\"type\":\"IMPORT\",\"message\":\"Đã nhập 100 hộp Panadol\"}";
        verify(stringRedisTemplate).convertAndSend("pharmacy-alerts", expectedJson);

        assertThat(centralSubscriber.getReceivedAlerts()).hasSize(1);
        assertThat(centralSubscriber.getReceivedAlerts().get(0).getType()).isEqualTo("IMPORT");
        assertThat(centralSubscriber.getReceivedAlerts().get(0).getMessage()).isEqualTo("Đã nhập 100 hộp Panadol");

        assertThat(branchSubscriber.getReceivedAlerts()).hasSize(1);
        assertThat(branchSubscriber.getReceivedAlerts().get(0).getMessage()).isEqualTo("Đã nhập 100 hộp Panadol");
    }
}
