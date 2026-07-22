package com.hk.file.controller;

import com.hk.common.core.domain.R;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.file.FileUtils;
import com.hk.file.service.ISysFileService;
import com.hk.system.api.convert.SysFileConvert;
import com.hk.system.api.domain.SysFile;
import com.hk.system.api.domain.vo.SysFileVO;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件请求处理
 *
 * @author hk
 */
@RestController
public class SysFileController {
    private static final Logger log = LoggerFactory.getLogger(SysFileController.class);

    @Resource
    private ISysFileService sysFileService;

    @Resource
    private SysFileConvert sysFileConvert;

    @PostMapping("upload")
    public R<SysFileVO> upload(MultipartFile file) {
        try {
            String url = sysFileService.uploadFile(file);
            SysFile sysFile = new SysFile();
            sysFile.setName(FileUtils.getName(url));
            sysFile.setUrl(url);
            return R.ok(sysFileConvert.toVo(sysFile));
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return R.fail(e.getMessage());
        }
    }

    @DeleteMapping("delete")
    public R<Boolean> delete(String fileUrl) {
        try {
            if (!FileUtils.validateFilePath(fileUrl)) {
                throw new Exception(StringUtils.format("资源文件({})非法，不允许删除。", fileUrl));
            }
            sysFileService.deleteFile(fileUrl);
            return R.ok();
        } catch (Exception e) {
            log.error("删除文件失败", e);
            return R.fail(e.getMessage());
        }
    }
}
