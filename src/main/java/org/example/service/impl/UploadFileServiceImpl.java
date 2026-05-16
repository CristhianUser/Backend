package org.example.service.impl;

import org.example.service.UploadFileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class UploadFileServiceImpl implements UploadFileService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public String urlString(MultipartFile file, String nombre) throws IOException {
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // --- Lógica de guardado ---
        String originalname = file.getOriginalFilename();
        String extension = originalname.substring(originalname.lastIndexOf("."));
        String uniqueFileName = nombre + "_" + UUID.randomUUID().toString() + extension;

        // 💡 location usa la ruta externa
        Path location = uploadPath.resolve(uniqueFileName);

        Files.copy(file.getInputStream(), location, StandardCopyOption.REPLACE_EXISTING);

        // 💡 Devolver la ruta relativa o el nombre de archivo para la base de datos
        // Usaremos un prefijo para que el navegador lo encuentre a través del mapeo
        return "/uploads/" + uniqueFileName;
    }
}
