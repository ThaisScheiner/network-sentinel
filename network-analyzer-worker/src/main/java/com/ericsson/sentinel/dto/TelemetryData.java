package com.ericsson.sentinel.dto;

import java.time.Instant;

public record TelemetryData(
        String antennaId,
        String region,
        double temperature,
        double trafficLoad,
        boolean errorStatus,
        Instant timestamp
) {}