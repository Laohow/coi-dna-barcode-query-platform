package com.zhangyuchen.coibackend.controller;

import com.zhangyuchen.coibackend.service.BoldImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/bold")
public class BoldImportController {

    private final BoldImportService importService;

    public BoldImportController(BoldImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/import-test")
    public ResponseEntity<Map<String, Object>> importFirstTen() throws IOException {
        return ResponseEntity.ok(importService.importFirstTen());
    }

    @GetMapping("/counts")
    public Map<String, Long> counts() {
        return importService.tableCounts();
    }
}
