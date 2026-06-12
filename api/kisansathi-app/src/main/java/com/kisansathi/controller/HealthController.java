package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

  @Value("${spring.application.name:kisansathi}")
  private String applicationName;

  @GetMapping
  public ResponseModel<Map<String, String>> health() {
    return ResponseModel.success(
        "Service is healthy",
        Map.of("status", "UP", "service", applicationName));
  }
}
