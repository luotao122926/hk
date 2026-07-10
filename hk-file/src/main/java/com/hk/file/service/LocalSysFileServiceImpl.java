package com.hk.file.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.file.FileUtils;
import com.hk.file.utils.FileUploadUtils;

/**
 * 本地文件存储
 *
 * @author hk
 */
@Primary
@Service
public class LocalSysFileServiceImpl implements ISysFileService {
    @Value("${file.prefix}")
    public String localFilePrefix;

    @Value("${file.domain}")
    public String domain;

    @Value("${file.path}")
    private String localFilePath;

    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        String name = FileUploadUtils.upload(localFilePath, file);
        return domain + localFilePrefix + name;
    }

    @Override
    public void deleteFile(String fileUrl) throws Exception {
        String localFile = StringUtils.substringAfter(fileUrl, localFilePrefix);
        FileUtils.deleteFile(localFilePath + localFile);
    }
}
