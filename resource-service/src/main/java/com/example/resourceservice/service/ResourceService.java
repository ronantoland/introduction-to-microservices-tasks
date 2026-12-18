package com.example.resourceservice.service;

import com.example.resourceservice.entity.Resource;
import com.example.resourceservice.exception.InvalidIdException;
import com.example.resourceservice.exception.ResourceNotFoundException;
import com.example.resourceservice.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ResourceService {

    private static final int CSV_MAX_LENGTH = 200;

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @Transactional
    public Long save(byte[] data) {
        Resource resource = new Resource(data);
        return resourceRepository.save(resource).getId();
    }

    @Transactional(readOnly = true)
    public byte[] getById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidIdException("Id must be a positive integer");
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
            throw new InvalidIdException("CSV id string must not exceed " + CSV_MAX_LENGTH + " characters");
        }

        List<Long> ids = parseCsvIds(csvIds);
        List<Long> deleted = new ArrayList<>();
        for (Long id : ids) {
            if (resourceRepository.existsById(id)) {
                resourceRepository.deleteById(id);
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
}
