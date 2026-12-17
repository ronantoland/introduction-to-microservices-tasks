package com.example.songservice.exception;

public class SongNotFoundException extends RuntimeException {

    public SongNotFoundException(Long id) {
        super("Song with ID=" + id + " not found");
    }
}
