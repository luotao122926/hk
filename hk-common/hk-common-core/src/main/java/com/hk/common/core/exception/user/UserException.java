package com.hk.common.core.exception.user;

import com.hk.common.core.exception.base.BaseException;

/**
 * 用户信息异常类
 * 
 * @author hk
 */
public class UserException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public UserException(String code, Object[] args)
    {
        super("user", code, args, null);
    }
}
