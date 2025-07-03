package org.zerock.b01.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileUploadService {
    String uploadImage(MultipartFile file) throws IOException;
    void deleteByUrl(String imageUrl);
}
