package com.hk.common.core.exception.file;

import com.hk.common.core.exception.base.BaseException;

/**
 * 文件信息异常类
 *
 * @author hk
 */
public class FileException extends BaseException {
    public FileException(String code, Object[] args, String msg) {
        super("hk-file", code, args, msg);
    }

}
