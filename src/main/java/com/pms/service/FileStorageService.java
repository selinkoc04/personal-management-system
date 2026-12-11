package com.pms.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Dosya depolama soyutlaması. Şu an yerel diske yazan bir implementasyon var;
 * ileride bulut depolama (S3 vb.) kullanılmak istenirse yeni bir implementasyon
 * yazmak yeterli olur, DocumentService değişmez.
 */
public interface FileStorageService {

    /** Dosyayı kaydeder ve benzersiz depolama adını döndürür. */
    String store(MultipartFile file);

    Resource load(String storedFileName);

    void delete(String storedFileName);
}
