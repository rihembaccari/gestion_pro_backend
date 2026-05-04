package com.clinisys.gestionpro.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadRoot;

    public FileStorageService(
            @Value("${app.upload-dir:./uploads/taches}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try { Files.createDirectories(this.uploadRoot); }
        catch (IOException e) { throw new RuntimeException("Cannot create upload directory", e); }
    }

    public StoredFile store(MultipartFile file) {
        String original    = sanitize(file.getOriginalFilename());
        String ext         = extension(original);
        String storageName = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        Path   target      = uploadRoot.resolve(storageName);
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + original, e);
        }
        return new StoredFile(original, storageName, file.getContentType(),
                "uploads/taches/" + storageName);
    }

    public void delete(String storageName) {
        if (storageName == null || storageName.isBlank()) return;
        try { Files.deleteIfExists(uploadRoot.resolve(storageName)); }
        catch (IOException ignored) {}
    }

    public Path resolve(String storageName) {
        return uploadRoot.resolve(storageName).normalize();
    }

    private String sanitize(String name) {
        if (name == null) return "file";
        return Paths.get(name).getFileName().toString();
    }
    private String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1) : "";
    }

    public record StoredFile(
            String nomFichier,
            String nomStockage,
            String typeMime,
            String cheminStockage
    ) {}
}