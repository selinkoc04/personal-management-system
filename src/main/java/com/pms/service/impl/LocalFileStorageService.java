package com.pms.service.impl;

import com.pms.config.PmsProperties;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Dosyaları yerel diske ({@code pms.storage.upload-dir}) kaydeder.
 * Klasör yolu {@link PmsProperties} üzerinden enjekte edilir.
 */
@Service
public class LocalFileStorageService implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg", "doc", "docx", "xls", "xlsx", "txt");

    private final Path rootDir;

    public LocalFileStorageService(PmsProperties properties) {
        this.rootDir = Path.of(properties.storage().uploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Yükleme klasörü oluşturulamadı: " + rootDir, e);
        }
    }

    @Override
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Lütfen bir dosya seçiniz.");
        }
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BusinessException("Bu dosya türüne izin verilmiyor. İzin verilenler: " + ALLOWED_EXTENSIONS);
        }
        String storedName = UUID.randomUUID() + "." + extension.toLowerCase();
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Dosya kaydedilemedi", e);
        }
        return storedName;
    }

    @Override
    public Resource load(String storedFileName) {
        try {
            Resource resource = new UrlResource(resolve(storedFileName).toUri());
            if (!resource.exists()) {
                throw new NotFoundException("Dosya bulunamadı: " + storedFileName);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new NotFoundException("Dosya bulunamadı: " + storedFileName);
        }
    }

    @Override
    public void delete(String storedFileName) {
        try {
            Files.deleteIfExists(resolve(storedFileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Dosya silinemedi", e);
        }
    }

    /** Yol manipülasyonunu (ör. "../../etc/passwd") engeller. */
    private Path resolve(String fileName) {
        Path path = rootDir.resolve(fileName).normalize();
        if (!path.startsWith(rootDir)) {
            throw new BusinessException("Geçersiz dosya yolu");
        }
        return path;
    }
}
