package com.example.resourceservice.mp3;

import com.example.resourceservice.dto.SongDto;
import com.example.resourceservice.exception.InvalidMp3Exception;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Component
public class Mp3MetadataExtractor {

    public SongDto extract(byte[] data, Long resourceId) {
        Metadata metadata = new Metadata();
        // Set the content type hint before parsing so Tika uses the correct parser
        metadata.set(Metadata.CONTENT_TYPE, "audio/mpeg");

        BodyContentHandler handler = new BodyContentHandler(-1);
        AutoDetectParser parser = new AutoDetectParser();
        ParseContext context = new ParseContext();

        try (ByteArrayInputStream stream = new ByteArrayInputStream(data)) {
            parser.parse(stream, handler, metadata, context);
        } catch (IOException | SAXException | TikaException e) {
            throw new InvalidMp3Exception("Failed to parse MP3 file: " + e.getMessage());
        }

        String detectedType = metadata.get(Metadata.CONTENT_TYPE);
        if (detectedType == null || (!detectedType.startsWith("audio/mpeg") && !detectedType.startsWith("audio/mp3"))) {
            throw new InvalidMp3Exception("File content is not a valid MP3");
        }

        String name = metadata.get(TikaCoreProperties.TITLE);
        String artist = metadata.get("xmpDM:artist");
        String album = metadata.get(XMPDM.ALBUM);
        String durationRaw = metadata.get(XMPDM.DURATION);
        String year = metadata.get(XMPDM.RELEASE_DATE);

        if (name == null) name = "";
        if (artist == null) artist = "";
        if (album == null) album = "";
        if (year == null) year = "";

        String duration = formatDuration(durationRaw);

        return new SongDto(resourceId, name, artist, album, duration, year);
    }

    private String formatDuration(String durationRaw) {
        if (durationRaw == null || durationRaw.isBlank()) {
            return "00:00";
        }
        try {
            double seconds = Double.parseDouble(durationRaw);
            long totalSeconds = Math.round(seconds);
            long minutes = totalSeconds / 60;
            long secs = totalSeconds % 60;
            return String.format("%02d:%02d", minutes, secs);
        } catch (NumberFormatException e) {
            return "00:00";
        }
    }
}
