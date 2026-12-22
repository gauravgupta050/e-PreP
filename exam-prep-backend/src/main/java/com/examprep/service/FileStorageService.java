package com.examprep.service;

import com.examprep.config.AppProperties;
import com.examprep.exception.ApiException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final Set<String> ALLOWED_EXT = Set.of(".pdf", ".png", ".jpg", ".jpeg", ".webp", ".mp4", ".webm");
    private final Path root;
    private final long maxBytes;

    public FileStorageService(AppProperties props) {
        this.root = Paths.get(props.getStorage().getUploadDir()).toAbsolutePath().normalize();
        this.maxBytes = props.getStorage().getMaxFileSizeBytes();
        try { Files.createDirectories(this.root); } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize upload directory", e);
        }
    }

    public record StoredFile(String storedFilename, String originalFilename, String mimeType, long sizeBytes, String sha256) {}

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "File is empty.");
        if (file.getSize() > maxBytes) throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds 100 MB.");
        String orig = file.getOriginalFilename() == null ? "file" : Paths.get(file.getOriginalFilename().replace("\\", "/")).getFileName().toString();
        orig = orig.replaceAll("[^A-Za-z0-9._-]", "_");
        int dot = orig.lastIndexOf('.');
        String ext = dot >= 0 ? orig.substring(dot).toLowerCase() : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported file type. Allowed: PDF, PNG, JPG, WEBP, MP4, WEBM.");
        }
        String stored = UUID.randomUUID() + ext;
        Path dest = safe(stored);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream in = new DigestInputStream(file.getInputStream(), md)) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
            return new StoredFile(stored, orig, file.getContentType() == null ? "application/octet-stream" : file.getContentType(),
                    file.getSize(), HexFormat.of().formatHex(md.digest()));
        } catch (Exception e) {
            try { Files.deleteIfExists(dest); } catch (IOException ignored) {}
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store uploaded file.");
        }
    }

    public Resource load(String storedFilename) {
        try {
            Resource r = new UrlResource(safe(storedFilename).toUri());
            if (!r.exists() || !r.isReadable()) throw new ApiException(HttpStatus.NOT_FOUND, "File not found.");
            return r;
        } catch (MalformedURLException e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "File not found.");
        }
    }

    public void deleteQuietly(String storedFilename) {
        if (storedFilename == null) return;
        try { Files.deleteIfExists(safe(storedFilename)); } catch (IOException ignored) {}
    }

    private Path safe(String name) {
        Path p = root.resolve(name).normalize();
        if (!p.startsWith(root)) throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file path.");
        return p;
    }
}
