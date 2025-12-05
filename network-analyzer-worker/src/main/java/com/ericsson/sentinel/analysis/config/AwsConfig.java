package com.ericsson.sentinel.analysis.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.awspring.cloud.sqs.support.converter.SqsMessagingMessageConverter; // <--- IMPORT NOVO
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.ec2.Ec2Client;

import java.net.URI;

@Configuration
public class AwsConfig {

    private static final URI LOCALSTACK_URI = URI.create("http://localhost:4566");
    private static final Region REGION = Region.US_EAST_1;
    private static final StaticCredentialsProvider CREDENTIALS = StaticCredentialsProvider.create(
            AwsBasicCredentials.create("teste", "teste"));

    @Bean
    public Ec2Client ec2Client() {
        return Ec2Client.builder()
                .endpointOverride(LOCALSTACK_URI)
                .region(REGION)
                .credentialsProvider(CREDENTIALS)
                .build();
    }

    @Bean
    public CloudWatchClient cloudWatchClient() {
        return CloudWatchClient.builder()
                .endpointOverride(LOCALSTACK_URI)
                .region(REGION)
                .credentialsProvider(CREDENTIALS)
                .build();
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    // --- A CORREÇÃO MÁGICA ESTÁ AQUI EMBAIXO ---
    @Bean
    public SqsMessagingMessageConverter sqsMessagingMessageConverter(ObjectMapper objectMapper) {
        SqsMessagingMessageConverter converter = new SqsMessagingMessageConverter();
        converter.setObjectMapper(objectMapper);
        // Isso diz: "Não tente adivinhar a classe pelo nome que veio na mensagem. Use a que o método pede."
        converter.setPayloadTypeHeaderValueFunction(msg -> null);
        return converter;
    }
}