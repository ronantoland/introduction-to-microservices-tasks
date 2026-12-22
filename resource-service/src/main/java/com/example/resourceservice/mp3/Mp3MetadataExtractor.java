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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Component
public class Mp3MetadataExtractor {

    private static final Logger log = LoggerFactory.getLogger(Mp3MetadataExtractor.class);
    private static final String INVALID_MP3_MESSAGE = "File content is not a valid MP3";

    public SongDto extract(byte[] data, Long resourceId) {
        Metadata metadata = new Metadata();

        BodyContentHandler handler = new BodyContentHandler(-1);
        AutoDetectParser parser = new AutoDetectParser();
        ParseContext context = new ParseContext();

        try (ByteArrayInputStream stream = new ByteArrayInputStream(data)) {
            parser.parse(stream, handler, metadata, context);
        } catch (IOException | SAXException | TikaException e) {
            log.warn("Failed to parse uploaded file as MP3", e);
            throw new InvalidMp3Exception(INVALID_MP3_MESSAGE);
        }

        String detectedType = metadata.get(Metadata.CONTENT_TYPE);
        if (detectedType == null || (!detectedType.startsWith("audio/mpeg") && !detectedType.startsWith("audio/mp3"))) {
            throw new InvalidMp3Exception(INVALID_MP3_MESSAGE);
        }

        String name = metadata.get(TikaCoreProperties.TITLE);
        String artist = metadata.get("xmpDM:artist");
        String album = metadata.get(XMPDM.ALBUM);
        String durationRaw = metadata.get(XMPDM.DURATION);
        String year = metadata.get(XMPDM.RELEASE_DATE);

        String duration = formatDuration(durationRaw);

        return new SongDto(resourceId, name, artist, album, duration, year);
    }

    private String formatDuration(String durationRaw) {
        if (durationRaw == null) {
            return null;
        }
        try {
            long totalSeconds = Math.round(Double.parseDouble(durationRaw));
            return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
        } catch (NumberFormatException e) {
            return durationRaw;
        }
    }
}
