package com.example.resourceservice.controller;

import com.example.resourceservice.dto.SongDto;
import com.example.resourceservice.service.ResourceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/resources", produces = MediaType.APPLICATION_JSON_VALUE)
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping(consumes = MediaType.ALL_VALUE)
    public ResponseEntity<Map<String, Long>> upload(HttpServletRequest request) throws IOException {
        String contentType = request.getContentType();
        byte[] data = request.getInputStream().readAllBytes();
        SongDto songDto = resourceService.save(data, contentType);
        return ResponseEntity.ok(Map.of("id", songDto.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getById(@PathVariable Long id) {
        byte[] data = resourceService.getById(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(data);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, List<Long>>> deleteByIds(@RequestParam String id) {
        List<Long> deleted = resourceService.deleteByIds(id);
        return ResponseEntity.ok(Map.of("ids", deleted));
    }
}
