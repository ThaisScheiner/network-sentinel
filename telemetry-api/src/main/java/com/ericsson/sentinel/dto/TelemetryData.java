package com.ericsson.sentinel.dto;

import java.time.Instant;

public record TelemetryData(
        String antennaId,       // ID da antena (ex: "ANT-001")
        String region,          // Região (ex: "SP-SUL")
        double temperature,     // Temperatura da CPU
        double trafficLoad,     // Carga de tráfego (0-100%)
        boolean errorStatus,    // Se está com erro
        Instant timestamp       // Hora da leitura
) {}