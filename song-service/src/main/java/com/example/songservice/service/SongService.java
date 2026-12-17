package com.example.songservice.service;

import com.example.songservice.dto.SongDto;
import com.example.songservice.dto.SongResponseDto;
import com.example.songservice.entity.Song;
import com.example.songservice.exception.InvalidIdException;
import com.example.songservice.exception.SongAlreadyExistsException;
import com.example.songservice.exception.SongNotFoundException;
import com.example.songservice.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SongService {

    private static final int CSV_MAX_LENGTH = 200;

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    @Transactional
    public Long create(SongDto dto) {
        if (songRepository.existsById(dto.getId())) {
            throw new SongAlreadyExistsException(dto.getId());
        }
        Song song = new Song(
                dto.getId(),
                dto.getName(),
                dto.getArtist(),
                dto.getAlbum(),
                dto.getDuration(),
                dto.getYear()
        );
        return songRepository.save(song).getId();
    }

    @Transactional(readOnly = true)
    public SongResponseDto getById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidIdException("Id must be a positive integer");
        }
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new SongNotFoundException(id));
        return toResponseDto(song);
    }

    @Transactional
    public List<Long> deleteByIds(String csvIds) {
        if (csvIds == null || csvIds.isBlank()) {
            throw new InvalidIdException("Id parameter must not be empty");
        }
        if (csvIds.length() > CSV_MAX_LENGTH) {
            throw new InvalidIdException("CSV id string must not exceed " + CSV_MAX_LENGTH + " characters");
        }

        List<Long> ids = parseCsvIds(csvIds);
        List<Long> deleted = new ArrayList<>();
        for (Long id : ids) {
            if (songRepository.existsById(id)) {
                songRepository.deleteById(id);
                deleted.add(id);
            }
        }
        return deleted;
    }

    private List<Long> parseCsvIds(String csvIds) {
        try {
            return Arrays.stream(csvIds.split(","))
                    .map(String::trim)
                    .map(s -> {
                        long val = Long.parseLong(s);
                        if (val <= 0) {
                            throw new InvalidIdException("Each id must be a positive integer, got: " + s);
                        }
                        return val;
                    })
                    .toList();
        } catch (NumberFormatException e) {
            throw new InvalidIdException("Id values must be integers, got invalid value in: " + csvIds);
        }
    }

    private SongResponseDto toResponseDto(Song song) {
        return new SongResponseDto(
                song.getId(),
                song.getName(),
                song.getArtist(),
                song.getAlbum(),
                song.getDuration(),
                song.getYear()
        );
    }
}
