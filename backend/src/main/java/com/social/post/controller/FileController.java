package com.social.post.controller;

import com.social.post.dto.Result;
import com.social.post.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping("/upload")
    public Result<Map<String, Object>> uploadFile(
            @RequestAttribute Long userId,
            @RequestParam("file") MultipartFile file) {
        Map<String, Object> result = fileService.uploadFile(file, userId);
        return Result.success(result);
    }
}
