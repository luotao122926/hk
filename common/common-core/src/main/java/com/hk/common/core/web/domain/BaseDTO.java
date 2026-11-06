package com.hk.common.core.web.domain;

/**
 * 数据传输对象基类。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
public class BaseDTO {

    /**
     * 业务状态。
     */
    private String status;

    /**
     * 备注信息。
     */
    private String remark;

    /**
     * 获取业务状态。
     *
     * @return 业务状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置业务状态。
     *
     * @param status 业务状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取备注信息。
     *
     * @return 备注信息
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置备注信息。
     *
     * @param remark 备注信息
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }
}
