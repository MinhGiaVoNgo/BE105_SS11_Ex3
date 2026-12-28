package com.pharmacy.pubsub.controller;

import com.pharmacy.pubsub.dto.PharmacyAlert;
import com.pharmacy.pubsub.dto.StockImportRequest;
import com.pharmacy.pubsub.publisher.PharmacyAlertPublisher;
import com.pharmacy.pubsub.subscriber.BranchDashboardSubscriber;
import com.pharmacy.pubsub.subscriber.PharmacyAlertSubscriber;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pharmacy")
public class PharmacyImportController {

    private final PharmacyAlertPublisher alertPublisher;
    private final PharmacyAlertSubscriber centralDashboardSubscriber;
    private final BranchDashboardSubscriber branchDashboardSubscriber;

    public PharmacyImportController(PharmacyAlertPublisher alertPublisher,
                                    PharmacyAlertSubscriber centralDashboardSubscriber,
                                    BranchDashboardSubscriber branchDashboardSubscriber) {
        this.alertPublisher = alertPublisher;
        this.centralDashboardSubscriber = centralDashboardSubscriber;
        this.branchDashboardSubscriber = branchDashboardSubscriber;
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importMedicine(@RequestBody StockImportRequest request) {
        PharmacyAlert published = alertPublisher.publishImportSuccess(request);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "PUBLISHED");
        body.put("channel", "pharmacy-alerts");
        body.put("payload", published);
        return ResponseEntity.ok(body);
    }

    @PostMapping("/alerts")
    public ResponseEntity<PharmacyAlert> sendCustomAlert(@RequestBody PharmacyAlert alert) {
        alertPublisher.publishAlert(alert);
        return ResponseEntity.ok(alert);
    }

    @GetMapping("/dashboard/alerts")
    public Map<String, Object> getDashboardAlerts() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("centralDashboard", centralDashboardSubscriber.getReceivedAlerts());
        result.put("branchDashboard", branchDashboardSubscriber.getReceivedAlerts());
        return result;
    }
}
