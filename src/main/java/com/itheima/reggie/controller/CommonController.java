package com.itheima.reggie.controller;

import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.util.UUID;

/**
 * 文件上传与下载（课件 10.3.3 图片上传）
 */
@Slf4j
@RestController
@RequestMapping("/common")
public class CommonController {

    /** 图片保存目录，对应 application.yml 中的 reggie.path */
    @Value("${reggie.path}")
    private String basePath;

    /**
     * 文件上传：返回生成的文件名，页面再用 /common/download?name=xxx 展示
     */
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return R.error("上传文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 使用 UUID 重新生成文件名，避免重名覆盖
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        File dir = new File(basePath);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new CustomException("图片目录创建失败：" + basePath);
        }
        try {
            file.transferTo(new File(basePath + fileName));
            log.info("上传文件成功，保存为：{}", fileName);
            return R.success(fileName);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new CustomException("文件上传失败");
        }
    }

    /**
     * 文件下载：以流的形式写回浏览器，页面 img 标签可直接展示
     */
    @GetMapping("/download")
    public void download(String name, HttpServletResponse response) {
        File file = new File(basePath + name);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        try (FileInputStream inputStream = new FileInputStream(file);
             ServletOutputStream outputStream = response.getOutputStream()) {
            response.setContentType("image/jpeg");
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();
        } catch (Exception e) {
            log.error("文件下载失败", e);
        }
    }
}
