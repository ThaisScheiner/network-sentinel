package com.ericsson.sentinel.controller;

import com.ericsson.sentinel.dto.TelemetryData;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/telemetry")
public class TelemetryController {

    private final SqsTemplate sqsTemplate;

    public TelemetryController(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }

    @PostMapping
    public ResponseEntity<String> ingest(@RequestBody TelemetryData data) {
        // Adiciona timestamp se não vier
        var enrichedData = new TelemetryData(
                data.antennaId(),
                data.region(),
                data.temperature(),
                data.trafficLoad(),
                data.errorStatus(),
                Instant.now()
        );

        // Envia para a fila SQS criada no script inicial
        sqsTemplate.send(to -> to.queue("telemetry-queue").payload(enrichedData));

        return ResponseEntity.accepted().body("Telemetria recebida e enfileirada.");
    }
}