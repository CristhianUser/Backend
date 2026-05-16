package org.example.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UploadFileService {
    String urlString(MultipartFile file, String nombre) throws IOException;
}
