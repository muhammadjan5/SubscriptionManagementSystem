package com.mfsys.SubscriptionManagementSystem.controller;
import com.mfsys.SubscriptionManagementSystem.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/features")
public class DemoController {

    // Basic Feature - Available in Basic, Premium, Enterprise subscriptions
    @GetMapping("/basic/dashboard")
    public ResponseEntity<ApiResponse> getBasicDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "Welcome to your basic dashboard");
        data.put("feature", "Basic Dashboard");
        ApiResponse response = new ApiResponse(true, "Basic dashboard accessed", data);
        return ResponseEntity.ok(response);
    }

    // Premium Feature - Available only in Premium and Enterprise subscriptions
    @GetMapping("/premium/analytics")
    public ResponseEntity<ApiResponse> getPremiumAnalytics() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "Advanced analytics data");
        data.put("feature", "Premium Analytics");
        data.put("charts", new String[]{"Revenue", "Users", "Engagement"});
        ApiResponse response = new ApiResponse(true, "Premium analytics accessed", data);
        return ResponseEntity.ok(response);
    }

    // Enterprise Feature - Available only in Enterprise subscription
    @GetMapping("/enterprise/reports")
    public ResponseEntity<ApiResponse> getEnterpriseReports() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "Enterprise-level reports");
        data.put("feature", "Enterprise Reports");
        data.put("reportTypes", new String[]{"Custom", "Scheduled", "AI-Powered"});
        ApiResponse response = new ApiResponse(true, "Enterprise reports accessed", data);
        return ResponseEntity.ok(response);
    }

    // Create Feature - POST method example
    @PostMapping("/premium/create-project")
    public ResponseEntity<ApiResponse> createProject(@RequestBody Map<String, Object> projectData) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "Project created successfully");
        data.put("projectName", projectData.get("name"));
        data.put("feature", "Create Project");
        ApiResponse response = new ApiResponse(true, "Project created", data);
        return ResponseEntity.ok(response);
    }

    // Admin Feature - DELETE method example
    @DeleteMapping("/enterprise/admin/users/{userId}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "User deleted successfully");
        data.put("userId", userId);
        data.put("feature", "Admin User Management");
        ApiResponse response = new ApiResponse(true, "User deleted", data);
        return ResponseEntity.ok(response);
    }
}
