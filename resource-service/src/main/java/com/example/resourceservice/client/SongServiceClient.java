package com.example.resourceservice.client;

import com.example.resourceservice.dto.SongDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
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
        } catch (Exception e) {
            log.error("Failed to create song metadata for resource id={}: {}", dto.getId(), e.getMessage());
        }
    }

    public void deleteMetadata(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        try {
            String csv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
            restTemplate.delete(songServiceUrl + "/songs?id=" + csv);
        } catch (Exception e) {
            log.error("Failed to delete song metadata for ids={}: {}", ids, e.getMessage());
        }
    }
}
