package com.example.resourceservice.service;

import com.example.resourceservice.client.SongServiceClient;
import com.example.resourceservice.dto.SongDto;
import com.example.resourceservice.entity.Resource;
import com.example.resourceservice.exception.InvalidIdException;
import com.example.resourceservice.exception.InvalidMp3Exception;
import com.example.resourceservice.exception.ResourceNotFoundException;
import com.example.resourceservice.mp3.Mp3MetadataExtractor;
import com.example.resourceservice.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ResourceService {

    private static final int CSV_MAX_LENGTH = 200;
    private static final String AUDIO_MPEG = "audio/mpeg";

    private final ResourceRepository resourceRepository;
    private final Mp3MetadataExtractor mp3MetadataExtractor;
    private final SongServiceClient songServiceClient;

    public ResourceService(ResourceRepository resourceRepository,
                           Mp3MetadataExtractor mp3MetadataExtractor,
                           SongServiceClient songServiceClient) {
        this.resourceRepository = resourceRepository;
        this.mp3MetadataExtractor = mp3MetadataExtractor;
        this.songServiceClient = songServiceClient;
    }

    @Transactional
    public SongDto save(byte[] data, String contentType) {
        if (contentType == null || !contentType.startsWith(AUDIO_MPEG)) {
            throw new InvalidMp3Exception("Invalid file format: " + contentType + ". Only MP3 files are allowed");
        }

        Resource resource = new Resource(data);
        Long id = resourceRepository.save(resource).getId();

        SongDto songDto = mp3MetadataExtractor.extract(data, id);
        songServiceClient.createMetadata(songDto);

        return songDto;
    }

    @Transactional(readOnly = true)
    public byte[] getById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidIdException("Invalid value '" + id + "' for ID. Must be a positive integer");
        }
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(id));
        return resource.getData();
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
            if (resourceRepository.existsById(id)) {
                resourceRepository.deleteById(id);
                deleted.add(id);
            }
        }

        if (!deleted.isEmpty()) {
            songServiceClient.deleteMetadata(deleted);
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
}
