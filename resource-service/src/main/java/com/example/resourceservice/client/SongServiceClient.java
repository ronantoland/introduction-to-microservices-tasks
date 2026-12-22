package com.example.resourceservice.client;

import com.example.resourceservice.dto.SongDto;
import com.example.resourceservice.exception.InvalidMp3Exception;
import com.example.resourceservice.exception.SongServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SongServiceClient {

    private static final Logger log = LoggerFactory.getLogger(SongServiceClient.class);

    private final RestTemplate restTemplate;
    private final String songServiceUrl;

    public SongServiceClient(RestTemplate restTemplate,
                             @Value("${song.service.url}") String songServiceUrl) {
        this.restTemplate = restTemplate;
        this.songServiceUrl = songServiceUrl;
    }

    public void createMetadata(SongDto dto) {
        try {
            restTemplate.postForEntity(songServiceUrl + "/songs", dto, Void.class);
        } catch (HttpClientErrorException.BadRequest e) {
            throw new InvalidMp3Exception("Invalid MP3 metadata: " + describeRejection(e));
        } catch (RestClientException e) {
            log.error("Failed to create song metadata for resource id={}: {}", dto.getId(), e.getMessage());
            throw new SongServiceException("Failed to save song metadata", e);
        }
    }

    public void deleteMetadata(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        try {
            String csv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
            restTemplate.delete(songServiceUrl + "/songs?id=" + csv);
        } catch (RestClientException e) {
            log.error("Failed to delete song metadata for ids={}: {}", ids, e.getMessage());
            throw new SongServiceException("Failed to delete song metadata", e);
        }
    }

    private String describeRejection(HttpClientErrorException e) {
        try {
            Map<?, ?> body = e.getResponseBodyAs(Map.class);
            if (body != null && body.get("details") instanceof Map<?, ?> details) {
                return details.entrySet().stream()
                        .map(entry -> entry.getKey() + ": " + entry.getValue())
                        .collect(Collectors.joining(", "));
            }
        } catch (RuntimeException ignored) {
            // fall through to the generic message
        }
        return "rejected by Song Service";
    }
}
