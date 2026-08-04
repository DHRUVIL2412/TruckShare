package com.truckshare.service;

import com.truckshare.dto.DocumentUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentInterface {

    DocumentUploadResponse uploadDocument(MultipartFile file);
}