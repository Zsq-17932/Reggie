package com.itheima.reggie.controller;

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
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传和下载
 */
@Slf4j
@RestController
@RequestMapping("/common")
public class CommonController {

    /** 图片保存路径，配置在 application.yml 的 reggie.path */
    @Value("${reggie.path}")
    private String basePath;

    /**
     * 文件上传
     * <p>
     * 页面提交的文件是一个临时文件，本次请求结束后会被删除，
     * 所以必须把它转存到指定目录。
     */
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file) {
        // file 是一个临时文件，需要转存到指定位置，否则请求结束后临时文件会被删除
        log.info("上传文件：{}", file);

        // 原始文件名，如 abc.jpg
        String originalFilename = file.getOriginalFilename();
        // 后缀名 .jpg，用 UUID 重命名，避免同名覆盖
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + suffix;

        // 目录不存在则创建
        File dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            file.transferTo(new File(basePath + fileName));
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }
        // 返回新文件名，前端保存菜品时把这个名字存进数据库
        return R.success(fileName);
    }

    /**
     * 文件下载（以流的形式写回浏览器，浏览器会直接显示图片）
     */
    @GetMapping("/download")
    public void download(String name, HttpServletResponse response) {
        try (FileInputStream inputStream = new FileInputStream(new File(basePath + name));
             ServletOutputStream outputStream = response.getOutputStream()) {

            // 设置响应格式，告诉浏览器这是图片
            response.setContentType("image/jpeg");

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
                outputStream.flush();
            }
        } catch (Exception e) {
            log.error("图片下载失败：{}", name, e);
        }
    }
}
