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
            throw new InvalidIdException("Invalid value '" + id + "' for ID. Must be a positive integer");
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
            throw new InvalidIdException("CSV string is too long: received " + csvIds.length() + " characters, maximum allowed is " + CSV_MAX_LENGTH);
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
                        long val;
                        try {
                            val = Long.parseLong(s);
                        } catch (NumberFormatException e) {
                            throw new InvalidIdException("Invalid ID format: '" + s + "'. Only positive integers are allowed");
                        }
                        if (val <= 0) {
                            throw new InvalidIdException("Invalid value '" + s + "' for ID. Must be a positive integer");
                        }
                        return val;
                    })
                    .toList();
        } catch (InvalidIdException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidIdException("Invalid ID format in CSV: " + csvIds);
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
