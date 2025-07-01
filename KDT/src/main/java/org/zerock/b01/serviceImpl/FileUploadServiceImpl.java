package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.zerock.b01.service.FileUploadService;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@Log4j2
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {

    @Value("${org.zerock.upload.path}") // ✅ 실제 저장 경로
    private String uploadPath;

    @Value("${org.zerock.upload.image}") // ✅ URL로 반환될 경로
    private String uploadUrlPath;

    @Override
    public String uploadImage(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IOException("빈 파일입니다.");

        String originalName = file.getOriginalFilename();
        String extension = originalName.substring(originalName.lastIndexOf("."));
        String newName = UUID.randomUUID().toString() + extension;

        // 디렉토리 없으면 생성
        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();

        // 저장
        File saveFile = new File(uploadPath, newName);
        file.transferTo(saveFile);

        // 반환: 클라이언트가 접근할 URL
        return uploadUrlPath + "/" + newName;
    }
}
