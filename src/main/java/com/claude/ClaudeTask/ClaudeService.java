package com.claude.ClaudeTask;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
public class ClaudeService {

    private final BedrockRuntimeClient bedrockClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ClaudeService() {
        this.bedrockClient = BedrockRuntimeClient.builder()
                .region(Region.of("us-east-1")) // Region where Claude is supported
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("your_access_key", "your_secret_key")
                ))
                .build();
    }

    public String invokeClaude(String promptText, String queryText) {
        try {
            Map<String, Object> systemMessage = Map.of(
                    "role", "system",
                    "content", promptText
            );

            Map<String, Object> userMessage = Map.of(
                    "role", "user",
                    "content", queryText
            );

            Map<String, Object> body = Map.of(
                    "messages", List.of(systemMessage, userMessage),
                    "max_tokens", 300,
                    "temperature", 0.5
            );

            String requestBody = objectMapper.writeValueAsString(body);

            InvokeModelRequest request = InvokeModelRequest.builder()
                    .modelId("anthropic.claude-3-sonnet-20240229-v1:0")
                    .contentType("application/json")
                    .accept("application/json")
                    .body(SdkBytes.fromString(requestBody, StandardCharsets.UTF_8))
                    .build();

            InvokeModelResponse response = bedrockClient.invokeModel(request);
            return response.body().asUtf8String();
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke Claude: " + e.getMessage(), e);
        }
    }
}
