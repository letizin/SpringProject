package com.arca.service;

import com.arca.domain.Attachment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    /** 파일 1개 저장 후 Attachment(메타정보) 반환. postId는 호출측에서 세팅 */
    public Attachment save(MultipartFile file) {
        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);

            String orig = file.getOriginalFilename();
            String ext = "";
            if (orig != null && orig.contains(".")) {
                ext = orig.substring(orig.lastIndexOf('.'));
            }
            String savedName = UUID.randomUUID().toString().replace("-", "") + ext;
            Path target = dir.resolve(savedName);
            file.transferTo(target.toFile());

            Attachment att = new Attachment();
            att.setOrigName(orig);
            att.setSavedName(savedName);
            att.setFilePath(target.toAbsolutePath().toString());
            att.setFileSize(file.getSize());
            return att;
        } catch (IOException e) {
            throw new RuntimeException("파일 저장 실패: " + e.getMessage(), e);
        }
    }

    /** 디스크에서 파일 삭제 (실패해도 무시) */
    public void deleteQuietly(String filePath) {
        try {
            if (filePath != null) {
                Files.deleteIfExists(Paths.get(filePath));
            }
        } catch (IOException ignored) {
        }
    }
}
