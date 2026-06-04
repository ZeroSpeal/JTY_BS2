package com.jty.bs.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jty.bs.ai.dto.AiMessage;
import com.jty.bs.ai.dto.AiRequestDTO;
import com.jty.bs.ai.dto.AiResponseDTO;
import com.jty.bs.ai.dto.AiStreamChunkDTO;
import com.jty.bs.module.system.service.ApiConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

/**
 * DeepSeek API HTTP client.
 * Calls the OpenAI-compatible /v1/chat/completions endpoint
 * via RestTemplate with configurable timeout.
 *
 * API URL / Key / Model are read from ApiConfigService at runtime,
 * so changes via the settings UI take effect immediately without restart.
 */
@Slf4j
@Component
public class DeepSeekClient {

    @Resource
    private ApiConfigService apiConfigService;

    @Resource
    private RestTemplate restTemplate;

    /**
     * Send a chat completion request to DeepSeek.
     *
     * @param messages conversation context (system + user messages)
     * @return parsed API response
     * @throws ResourceAccessException on timeout or connection failure
     */
    public AiResponseDTO chat(List<AiMessage> messages) {
        // Read config dynamically — supports runtime changes
        String apiUrl = apiConfigService.getApiUrl();
        String apiKey = apiConfigService.getApiKey();
        String model = apiConfigService.getModel();

        // Build request body
        AiRequestDTO request = new AiRequestDTO();
        request.setModel(model);
        request.setMessages(messages);
        request.setTemperature(0.7);
        request.setMaxTokens(2048);
        request.setStream(false);

        // Build HTTP headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<AiRequestDTO> entity = new HttpEntity<>(request, headers);

        log.info("Calling AI API: url={}, model={}, messages count={}", maskUrl(apiUrl), model, messages.size());

        // Execute POST request
        ResponseEntity<AiResponseDTO> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                AiResponseDTO.class
        );

        AiResponseDTO body = response.getBody();
        if (body != null && body.getUsage() != null) {
            log.info("AI response: tokens used={}", body.getUsage().getTotalTokens());
        }

        return body;
    }

    /**
     * Send a streaming chat completion request.
     * Each SSE chunk is parsed and passed to the {@code onChunk} callback.
     * The callback receives the delta content string (null when stream ends).
     *
     * @param messages conversation context
     * @param onChunk  callback for each text chunk; receives (content, isDone)
     */
    public void chatStream(List<AiMessage> messages, Consumer<String> onChunk) {
        String apiUrl = apiConfigService.getApiUrl();
        String apiKey = apiConfigService.getApiKey();
        String model = apiConfigService.getModel();

        AiRequestDTO request = new AiRequestDTO();
        request.setModel(model);
        request.setMessages(messages);
        request.setTemperature(0.7);
        request.setMaxTokens(2048);
        request.setStream(true);  // Enable SSE streaming

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<AiRequestDTO> entity = new HttpEntity<>(request, headers);

        log.info("Streaming AI API: url={}, model={}, messages={}", maskUrl(apiUrl), model, messages.size());

        ObjectMapper mapper = new ObjectMapper();

        restTemplate.execute(apiUrl, HttpMethod.POST, requestCallback -> {
            requestCallback.getBody().write(mapper.writeValueAsBytes(request));
            requestCallback.getHeaders().putAll(headers);
        }, (ResponseExtractor<Void>) response -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
                String line;
                StringBuilder fullAnswer = new StringBuilder();

                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6).trim();
                        if ("[DONE]".equals(data)) {
                            break;
                        }
                        try {
                            AiStreamChunkDTO chunk = mapper.readValue(data, AiStreamChunkDTO.class);
                            String content = chunk.getDeltaContent();
                            if (content != null) {
                                fullAnswer.append(content);
                                onChunk.accept(content);
                            }
                        } catch (Exception e) {
                            // Skip malformed JSON chunks
                            log.debug("Skipping unparseable chunk: {}", data);
                        }
                    }
                }

                log.info("Stream complete: {} chars received", fullAnswer.length());
            }
            return null;
        });
    }

    private String maskUrl(String url) {
        if (url == null) return null;
        return url.replaceAll("//[^@]+@", "//***@");
    }
}
