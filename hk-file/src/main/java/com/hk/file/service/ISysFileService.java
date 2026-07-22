package com.hk.file.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口
 *
 * @author hk
 */
public interface ISysFileService {

    String uploadFile(MultipartFile file) throws Exception;

    void deleteFile(String fileUrl) throws Exception;
}
