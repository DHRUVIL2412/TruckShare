package com.truckshare.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.truckshare.dto.DocumentUploadResponse;
import com.truckshare.service.DocumentInterface;

@RestController
@RequestMapping("/api/document")
public class DocumentController {

    private final DocumentInterface documentInterface;

    public DocumentController(DocumentInterface documentInterface) {
        this.documentInterface = documentInterface;
    }

    @PostMapping("/upload")
    public ResponseEntity<DocumentUploadResponse> upload(
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(documentInterface.uploadDocument(file));
    }
}