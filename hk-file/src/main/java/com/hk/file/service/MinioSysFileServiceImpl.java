package com.hk.file.service;

import com.hk.common.core.utils.StringUtils;
import com.hk.file.config.MinioConfig;
import com.hk.file.utils.FileUploadUtils;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * Minio 文件存储
 *
 * @author hk
 */
@Service
public class MinioSysFileServiceImpl implements ISysFileService {
    @Resource
    private MinioConfig minioConfig;

    @Resource
    private MinioClient client;

    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream()) {
            String fileName = FileUploadUtils.extractFilename(file);
            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(fileName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build();
            client.putObject(args);
            return minioConfig.getUrl() + "/" + minioConfig.getBucketName() + "/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("Minio failed to upload file", e);
        }
    }

    @Override
    public void deleteFile(String fileUrl) throws Exception {
        try {
            String minioFile = StringUtils.substringAfter(fileUrl, minioConfig.getBucketName());
            client.removeObject(RemoveObjectArgs.builder().bucket(minioConfig.getBucketName()).object(minioFile).build());
        } catch (Exception e) {
            throw new RuntimeException("Minio failed to delete file", e);
        }
    }
}
