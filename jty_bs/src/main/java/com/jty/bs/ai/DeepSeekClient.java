package com.jty.bs.ai;

import com.jty.bs.ai.dto.AiMessage;
import com.jty.bs.ai.dto.AiRequestDTO;
import com.jty.bs.ai.dto.AiResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.List;

/**
 * DeepSeek API HTTP client.
 * Calls the OpenAI-compatible /v1/chat/completions endpoint
 * via RestTemplate with configurable timeout.
 *
 * Frontend NEVER calls this directly — all AI requests go through
 * the backend ChatController → ChatService → DeepSeekClient.
 */
@Slf4j
@Component
public class DeepSeekClient {

    @Value("${deepseek.api.url}")
    private String apiUrl;

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.model:deepseek-chat}")
    private String model;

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

        log.info("Calling DeepSeek API: model={}, messages count={}", model, messages.size());

        // Execute POST request
        ResponseEntity<AiResponseDTO> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                AiResponseDTO.class
        );

        AiResponseDTO body = response.getBody();
        if (body != null && body.getUsage() != null) {
            log.info("DeepSeek response: tokens used={}", body.getUsage().getTotalTokens());
        }

        return body;
    }
}
