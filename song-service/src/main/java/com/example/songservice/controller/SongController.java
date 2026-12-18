package com.example.songservice.controller;

import com.example.songservice.dto.SongDto;
import com.example.songservice.dto.SongResponseDto;
import com.example.songservice.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/songs", produces = MediaType.APPLICATION_JSON_VALUE)
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Long>> create(@Valid @RequestBody SongDto dto) {
        Long id = songService.create(dto);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongResponseDto> getById(@PathVariable Long id) {
        SongResponseDto song = songService.getById(id);
        return ResponseEntity.ok(song);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, List<Long>>> deleteByIds(@RequestParam String id) {
        List<Long> deleted = songService.deleteByIds(id);
        return ResponseEntity.ok(Map.of("ids", deleted));
    }
}
