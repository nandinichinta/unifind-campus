package com.campus.unifind.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ImageStorageService {
    private final Path root;
    public ImageStorageService(@Value("${app.upload-dir:./uploads}") String directory) { root = Paths.get(directory).toAbsolutePath().normalize(); }
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return "";
        if (file.getSize() > 5L * 1024 * 1024) throw new IllegalArgumentException("Photo must be 5 MB or smaller.");
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null || image.getWidth() > 8000 || image.getHeight() > 8000) throw new IllegalArgumentException("Choose a valid JPEG or PNG photo (maximum 8000 × 8000 pixels).");
            String extension = "image/jpeg".equalsIgnoreCase(file.getContentType()) ? ".jpg" : "image/png".equalsIgnoreCase(file.getContentType()) ? ".png" : null;
            if (extension == null) throw new IllegalArgumentException("Photos must be JPEG or PNG files.");
            Files.createDirectories(root);
            String filename = UUID.randomUUID() + extension;
            Files.copy(file.getInputStream(), root.resolve(filename));
            return "/uploads/" + filename;
        } catch (IOException e) { throw new IllegalStateException("Photo could not be saved. Please try again.", e); }
    }
}
