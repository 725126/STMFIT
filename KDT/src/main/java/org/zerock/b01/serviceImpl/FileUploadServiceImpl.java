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

    @Value("${org.zerock.upload.imageUrl}") // ✅ URL로 반환될 경로
    private String uploadImageUrl;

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
        return uploadImageUrl + "/" + newName;
    }

    @Override
    public void deleteByUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return;

        // URL에서 파일명 추출
        String filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
        File targetFile = new File(uploadPath, filename);

        if (targetFile.exists()) {
            boolean deleted = targetFile.delete();
            if (!deleted) {
                log.warn("이미지 삭제 실패: {}", filename);
            } else {
                log.info("이미지 삭제 완료: {}", filename);
            }
        } else {
            log.info("삭제 대상 이미지 없음 (이미 삭제된 파일일 수 있음): {}", filename);
        }
    }

}
