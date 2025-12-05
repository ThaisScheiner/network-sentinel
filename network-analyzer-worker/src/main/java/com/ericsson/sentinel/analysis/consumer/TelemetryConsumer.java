package com.ericsson.sentinel.analysis.consumer;

import com.ericsson.sentinel.dto.TelemetryData; // <--- IMPORT ATUALIZADO
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.RebootInstancesRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.nio.charset.StandardCharsets;

@Component
public class TelemetryConsumer {

    private final S3Client s3Client;
    private final SnsClient snsClient;
    private final Ec2Client ec2Client;
    private final ObjectMapper objectMapper;

    public TelemetryConsumer(S3Client s3Client, SnsClient snsClient, Ec2Client ec2Client, ObjectMapper objectMapper) {
        this.s3Client = s3Client;
        this.snsClient = snsClient;
        this.ec2Client = ec2Client;
        this.objectMapper = objectMapper;
    }

    @SqsListener("telemetry-queue")
    public void process(TelemetryData data) {
        System.out.println("📡 Analisando antena: " + data.antennaId());

        saveToDataLake(data);

        if (data.temperature() > 75.0) {
            System.err.println("🔥 ALERTA CRÍTICO: Antena " + data.antennaId() + " superaquecendo (" + data.temperature() + "ºC)!");
            triggerRecoveryProtocol(data);
        } else {
            System.out.println("✅ Status da antena " + data.antennaId() + " está normal.");
        }
    }

    private void saveToDataLake(TelemetryData data) {
        try {
            String json = objectMapper.writeValueAsString(data);
            String fileName = "logs/" + data.antennaId() + "-" + data.timestamp().toEpochMilli() + ".json";

            PutObjectRequest putOb = PutObjectRequest.builder()
                    .bucket("telemetry-data-lake")
                    .key(fileName)
                    .build();

            s3Client.putObject(putOb, RequestBody.fromString(json, StandardCharsets.UTF_8));
            System.out.println("💾 Log de telemetria arquivado no S3.");

        } catch (Exception e) {
            System.err.println("Erro ao salvar no S3: " + e.getMessage());
        }
    }

    private void triggerRecoveryProtocol(TelemetryData data) {
        try {
            String message = "ALERTA: Antena " + data.antennaId() + " atingiu " + data.temperature() + "ºC. Reboot iniciado.";
            String topicArn = "arn:aws:sns:us-east-1:000000000000:network-alerts-topic";

            snsClient.publish(PublishRequest.builder()
                    .topicArn(topicArn)
                    .message(message)
                    .subject("FALHA CRÍTICA 5G")
                    .build());

            System.out.println("📢 Notificação SNS enviada.");
        } catch (Exception e) {
            System.err.println("Falha ao enviar SNS: " + e.getMessage());
        }

        try {
            System.out.println("🤖 Iniciando protocolo de Self-Healing (Reboot)...");
            ec2Client.describeInstances().reservations().forEach(res ->
                    res.instances().forEach(ins -> {
                        ec2Client.rebootInstances(RebootInstancesRequest.builder()
                                .instanceIds(ins.instanceId())
                                .build());
                        System.out.println("✅ Comando REBOOT enviado para " + ins.instanceId());
                    })
            );
        } catch (Exception e) {
            System.err.println("Falha ao contatar EC2: " + e.getMessage());
        }
    }
}