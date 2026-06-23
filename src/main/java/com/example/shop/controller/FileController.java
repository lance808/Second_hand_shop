package com.example.shop.controller;

import com.example.shop.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FileController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            String ext = file.getOriginalFilename();
            if (ext != null && ext.contains(".")) {
                ext = ext.substring(ext.lastIndexOf("."));
            } else {
                ext = ".jpg";
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            Path path = Paths.get(uploadDir, fileName);
            Files.write(path, file.getBytes());
            return Result.success("/uploads/" + fileName);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
