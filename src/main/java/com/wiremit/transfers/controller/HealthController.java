package com.wiremit.transfers.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {

        try (Connection connection =
                     dataSource.getConnection()) {

            if (connection.isValid(2)) {

                return ResponseEntity.ok(
                        Map.of("status", "ok"));
            }

        } catch (SQLException exception) {

            return databaseUnavailable();
        }

        return databaseUnavailable();
    }

    private ResponseEntity<Map<String, String>>
    databaseUnavailable() {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "status", "error",
                        "message", "Database unavailable"
                ));
    }
}