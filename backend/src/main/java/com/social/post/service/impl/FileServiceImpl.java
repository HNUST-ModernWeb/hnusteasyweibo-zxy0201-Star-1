package com.social.post.service.impl;

import com.social.post.entity.FileEntity;
import com.social.post.mapper.FileMapper;
import com.social.post.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private FileMapper fileMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    @Transactional
    public Map<String, Object> uploadFile(MultipartFile file, Long userId) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            String newFilename = UUID.randomUUID().toString() + "." + extension;

            File directory = new File(uploadPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            Path filePath = Paths.get(uploadPath, newFilename);
            Files.write(filePath, file.getBytes());

            FileEntity fileEntity = new FileEntity();
            fileEntity.setFileName(originalFilename);
            fileEntity.setFilePath(filePath.toString());
            fileEntity.setFileUrl("/uploads/" + newFilename);
            fileEntity.setFileSize(file.getSize());
            fileEntity.setFileType(extension);
            fileEntity.setUploadUserId(userId);
            fileEntity.setStatus(1);
            fileEntity.setCreateTime(LocalDateTime.now());

            fileMapper.insert(fileEntity);

            Map<String, Object> result = new HashMap<>();
            result.put("url", fileEntity.getFileUrl());
            result.put("fileName", originalFilename);
            result.put("fileSize", file.getSize());

            return result;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
}
