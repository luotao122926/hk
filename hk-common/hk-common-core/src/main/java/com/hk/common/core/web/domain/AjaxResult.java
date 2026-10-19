package com.hk.common.core.web.domain;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.hk.common.core.constant.HttpStatus;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一操作响应结果。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public class AjaxResult<T> implements Serializable {

    /**
     * 成功状态码。
     */
    public static final int SUCCESS = HttpStatus.SUCCESS;

    /**
     * 失败状态码。
     */
    public static final int FAIL = HttpStatus.ERROR;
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
     * 序列化版本号。
     */
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 响应状态码。
     */
    private int code;

    /**
     * 响应消息。
     */
    private String msg;

    /**
     * 泛型响应数据。
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    /**
     * 兼容历史接口的顶层扩展属性。
     */
    private transient Map<String, Object> extensionAttributes = new LinkedHashMap<>();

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
        this(code, msg, null);
    }

    /**
     * 初始化一个新创建的 AjaxResult 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     * @param data 数据对象
     */
    public AjaxResult(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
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
     * @param <T>  数据类型
     * @return 成功结果
     */
    public static <T> AjaxResult<T> ok(T data) {
        return AjaxResult.success(data);
    }

    /**
     * 返回带数据和消息的成功结果，兼容原有统一响应调用方式。
     *
     * @param data 返回数据
     * @param msg  返回消息
     * @param <T>  数据类型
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
     * @param <T>  数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(T data) {
        return new AjaxResult<>(HttpStatus.ERROR, null, data);
    }

    /**
     * 返回带失败数据和消息的结果。
     *
     * @param data 失败数据
     * @param msg  失败消息
     * @param <T>  数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(T data, String msg) {
        return new AjaxResult<>(HttpStatus.ERROR, msg, data);
    }

    /**
     * 返回自定义状态码的失败结果。
     *
     * @param code 状态码
     * @param msg  失败消息
     * @param <T>  数据类型
     * @return 失败结果
     */
    public static <T> AjaxResult<T> fail(int code, String msg) {
        return new AjaxResult<>(code, msg, null);
    }

    /**
     * 判断响应是否成功。
     *
     * @param result 响应结果
     * @return 是否成功
     */
    public static boolean isSuccess(AjaxResult<?> result) {
        return result != null && result.isSuccess();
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
     * 是否为成功消息
     *
     * @return 结果
     */
    @JsonIgnore
    public boolean isSuccess() {
        return code == HttpStatus.SUCCESS;
    }

    /**
     * 是否为警告消息
     *
     * @return 结果
     */
    @JsonIgnore
    public boolean isWarn() {
        return code == HttpStatus.WARN;
    }

    /**
     * 是否为错误消息
     *
     * @return 结果
     */
    @JsonIgnore
    public boolean isError() {
        return code == HttpStatus.ERROR;
    }

    /**
     * 获取响应状态码。
     *
     * @return 响应状态码
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置响应状态码。
     *
     * @param code 响应状态码
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取响应消息。
     *
     * @return 响应消息
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 设置响应消息。
     *
     * @param msg 响应消息
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * 追加顶层扩展属性并支持链式调用。
     *
     * @param key   响应数据键
     * @param value 响应数据值
     * @return 当前响应结果
     */
    @SuppressWarnings("unchecked")
    public AjaxResult<T> put(String key, Object value) {
        switch (key) {
            case CODE_TAG -> setCode(toCode(value));
            case MSG_TAG -> setMsg(value == null ? null : String.valueOf(value));
            case DATA_TAG -> setData((T) value);
            default -> getExtensionAttributes().put(key, value);
        }
        return this;
    }

    /**
     * 按键读取响应属性，兼容历史 Map 访问方式。
     *
     * @param key 响应数据键
     * @return 响应属性值
     */
    public Object get(Object key) {
        if (CODE_TAG.equals(key)) {
            return code;
        }
        if (MSG_TAG.equals(key)) {
            return msg;
        }
        if (DATA_TAG.equals(key)) {
            return data;
        }
        return getExtensionAttributes().get(key);
    }

    /**
     * 获取需要平铺到 JSON 顶层的扩展属性。
     *
     * @return 顶层扩展属性
     */
    @JsonAnyGetter
    public Map<String, Object> getExtensionAttributes() {
        if (extensionAttributes == null) {
            extensionAttributes = new LinkedHashMap<>();
        }
        return extensionAttributes;
    }

    /**
     * 接收 JSON 中除标准字段以外的顶层扩展属性。
     *
     * @param key   扩展属性键
     * @param value 扩展属性值
     */
    @JsonAnySetter
    public void setExtensionAttribute(String key, Object value) {
        getExtensionAttributes().put(key, value);
    }

    /**
     * 获取泛型数据。
     *
     * @return 泛型数据
     */
    public T getData() {
        return data;
    }

    /**
     * 设置泛型数据。
     *
     * @param data 泛型数据
     * @return 当前结果对象
     */
    public AjaxResult<T> setData(T data) {
        this.data = data;
        return this;
    }

    /**
     * 将兼容入口传入的状态码转换为整数。
     *
     * @param value 状态码值
     * @return 整数状态码
     * @throws IllegalArgumentException 状态码不是数值时抛出
     */
    private int toCode(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("响应状态码必须为数值类型");
    }
}
