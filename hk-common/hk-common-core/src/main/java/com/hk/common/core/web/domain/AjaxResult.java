package com.hk.common.core.web.domain;

import com.hk.common.core.constant.HttpStatus;
import com.hk.common.core.utils.StringUtils;

import java.util.HashMap;
import java.util.Objects;

/**
 * 操作消息提醒
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
public class AjaxResult<T> extends HashMap<String, Object> {

    /**
     * 成功状态码。
     */
    public static final int SUCCESS = HttpStatus.SUCCESS;

    /**
     * 失败状态码。
     */
    public static final int FAIL = HttpStatus.ERROR;

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    public static final String CODE_TAG = "code";

    /**
     * 返回内容
     */
    public static final String MSG_TAG = "msg";

    /**
     * 数据对象
     */
    public static final String DATA_TAG = "data";

    /**
     * 初始化一个新创建的 AjaxResult 对象，使其表示一个空消息。
     */
    public AjaxResult() {
    }

    /**
     * 初始化一个新创建的 AjaxResult 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     */
    public AjaxResult(int code, String msg) {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
    }

    /**
     * 初始化一个新创建的 AjaxResult 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     * @param data 数据对象
     */
    public AjaxResult(int code, String msg, Object data) {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
        if (StringUtils.isNotNull(data)) {
            super.put(DATA_TAG, data);
        }
    }

    /**
     * 返回成功消息
     *
     * @return 成功消息
     */
    public static <T> AjaxResult<T> success() {
        return AjaxResult.success("操作成功", null);
    }

    /**
     * 返回无数据成功结果，兼容原有统一响应调用方式。
     *
     * @return 成功结果
     */
    public static <T> AjaxResult<T> ok() {
        return new AjaxResult<>(HttpStatus.SUCCESS, "操作成功", null);
    }

    /**
     * 返回成功数据
     *
     * @return 成功消息
     */
    public static <T> AjaxResult<T> success(T data) {
        return AjaxResult.success("操作成功", data);
    }

    /**
     * 返回带数据成功结果，兼容原有统一响应调用方式。
     *
     * @param data 返回数据
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> AjaxResult<T> ok(T data) {
        return AjaxResult.success(data);
    }

    /**
     * 返回带数据和消息的成功结果，兼容原有统一响应调用方式。
     *
     * @param data 返回数据
     * @param msg 返回消息
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> AjaxResult<T> ok(T data, String msg) {
        return AjaxResult.success(msg, data);
    }

    /**
     * 返回成功消息
     *
     * @return 成功消息
     */
    public static AjaxResult<String> success(String data) {
        return AjaxResult.success("操作成功", data);
    }

    /**
     * 返回成功消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 成功消息
     */
    public static <T> AjaxResult<T> success(String msg, T data) {
        return new AjaxResult<>(HttpStatus.SUCCESS, msg, data);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @return 警告消息
     */
    public static <T> AjaxResult<T> warn(String msg) {
        return AjaxResult.warn(msg, null);
    }

    /**
     * 返回警告消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 警告消息
     */
    public static <T> AjaxResult<T> warn(String msg, T data) {
        return new AjaxResult<>(HttpStatus.WARN, msg, data);
    }

    /**
     * 返回错误消息
     *
     * @return 错误消息
     */
    public static <T> AjaxResult<T> error() {
        return AjaxResult.error("操作失败");
    }

    /**
     * 返回错误消息
     *
     * @param msg 返回内容
     * @return 错误消息
     */
    public static <T> AjaxResult<T> error(String msg) {
        return AjaxResult.error(msg, null);
    }

    /**
     * 返回错误消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 错误消息
     */
    public static <T> AjaxResult<T> error(String msg, T data) {
        return new AjaxResult<>(HttpStatus.ERROR, msg, data);
    }

    /**
     * 返回错误消息
     *
     * @param code 状态码
     * @param msg  返回内容
     * @return 错误消息
     */
    public static <T> AjaxResult<T> error(int code, String msg) {
        return new AjaxResult<>(code, msg, null);
    }

    /**
     * 返回失败结果。
     *
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail() {
        return new AjaxResult<>(HttpStatus.ERROR, "操作失败", null);
    }

    /**
     * 返回带失败消息的结果。
     *
     * @param msg 失败消息
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(String msg) {
        return new AjaxResult<>(HttpStatus.ERROR, msg, null);
    }

    /**
     * 返回带失败数据的结果。
     *
     * @param data 失败数据
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(T data) {
        return new AjaxResult<>(HttpStatus.ERROR, null, data);
    }

    /**
     * 返回带失败数据和消息的结果。
     *
     * @param data 失败数据
     * @param msg 失败消息
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(T data, String msg) {
        return new AjaxResult<>(HttpStatus.ERROR, msg, data);
    }

    /**
     * 返回自定义状态码的失败结果。
     *
     * @param code 状态码
     * @param msg 失败消息
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(int code, String msg) {
        return new AjaxResult<>(code, msg, null);
    }

    /**
     * 是否为成功消息
     *
     * @return 结果
     */
    public boolean isSuccess() {
        return Objects.equals(HttpStatus.SUCCESS, this.get(CODE_TAG));
    }

    /**
     * 是否为警告消息
     *
     * @return 结果
     */
    public boolean isWarn() {
        return Objects.equals(HttpStatus.WARN, this.get(CODE_TAG));
    }

    /**
     * 是否为错误消息
     *
     * @return 结果
     */
    public boolean isError() {
        return Objects.equals(HttpStatus.ERROR, this.get(CODE_TAG));
    }

    /**
     * 判断响应是否成功。
     *
     * @param result 响应结果
     * @return 是否成功
     */
    public static boolean isSuccess(AjaxResult<?> result) {
        return result != null && Objects.equals(HttpStatus.SUCCESS, result.get(CODE_TAG));
    }

    /**
     * 判断响应是否失败。
     *
     * @param result 响应结果
     * @return 是否失败
     */
    public static boolean isError(AjaxResult<?> result) {
        return !isSuccess(result);
    }

    /**
     * 获取响应状态码。
     *
     * @return 响应状态码
     */
    public int getCode() {
        Object value = get(CODE_TAG);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    /**
     * 设置响应状态码。
     *
     * @param code 响应状态码
     */
    public void setCode(int code) {
        put(CODE_TAG, code);
    }

    /**
     * 获取响应消息。
     *
     * @return 响应消息
     */
    public String getMsg() {
        Object value = get(MSG_TAG);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 设置响应消息。
     *
     * @param msg 响应消息
     */
    public void setMsg(String msg) {
        put(MSG_TAG, msg);
    }

    /**
     * 方便链式调用
     *
     * @param key   响应数据键
     * @param value 响应数据值
     * @return 当前响应结果
     */
    @Override
    public AjaxResult<T> put(String key, Object value) {
        super.put(key, value);
        return this;
    }

    /**
     * 获取泛型数据。
     *
     * @return 泛型数据
     */
    @SuppressWarnings("unchecked")
    public T getData() {
        return (T) get(DATA_TAG);
    }

    /**
     * 设置泛型数据。
     *
     * @param data 泛型数据
     * @return 当前结果对象
     */
    public AjaxResult<T> setData(T data) {
        put(DATA_TAG, data);
        return this;
    }
}
