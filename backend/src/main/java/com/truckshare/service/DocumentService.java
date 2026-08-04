package com.truckshare.service;

import com.truckshare.config.FileStorageProperties;
import com.truckshare.dto.DocumentUploadResponse;
import com.truckshare.exception.InvalidFileException;
import com.truckshare.service.DocumentInterface;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class DocumentService implements DocumentInterface {

    private final FileStorageProperties storageProperties;

    public DocumentService(FileStorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    @Override
    public DocumentUploadResponse uploadDocument(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Please select a PDF.");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new InvalidFileException("Only PDF files are allowed.");
        }

        try {

            Path uploadPath = Paths.get(storageProperties.getUploadDir());

            Files.createDirectories(uploadPath);

            String extension = ".pdf";

            String fileName = UUID.randomUUID() + extension;

            Path destination = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING);

            String url =
                    "http://localhost:8080/files/verification-docs/" + fileName;

            return new DocumentUploadResponse(
                    fileName,
                    url,
                    "Document uploaded successfully."
            );

        } catch (IOException e) {
            throw new RuntimeException("Unable to upload file.", e);
        }
    }
}