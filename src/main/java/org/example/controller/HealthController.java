package org.example.controller;

import org.example.util.NetworkUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "LAN File Transfer Service is running");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/network-info")
    public ResponseEntity<Map<String, Object>> getNetworkInfo() {
        Map<String, Object> response = new HashMap<>();
        String localIp = NetworkUtil.getLocalIpAddress();
        String hostname = NetworkUtil.getHostname();

        response.put("localIp", localIp);
        response.put("hostname", hostname);
        response.put("port", 8080);
        response.put("accessUrl", "http://" + localIp + ":8080");

        Map<String, String> interfaces = NetworkUtil.getAllNetworkInterfaces();
        response.put("networkInterfaces", interfaces);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/test-connection")
    public ResponseEntity<Map<String, Object>> testConnection(@RequestBody Map<String, Object> request) {
        String host = (String) request.get("host");
        Integer port = (Integer) request.get("port");

        Map<String, Object> response = new HashMap<>();
        boolean connected = NetworkUtil.testConnection(host, port != null ? port : 8080);

        response.put("connected", connected);
        response.put("host", host);
        response.put("port", port != null ? port : 8080);

        return ResponseEntity.ok(response);
    }
}
