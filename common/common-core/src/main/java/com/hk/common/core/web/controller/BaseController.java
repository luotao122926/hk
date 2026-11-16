package com.hk.common.core.web.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hk.common.core.constant.HttpStatus;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.web.page.PageUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.mybatis.SqlUtil;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.PageDomain;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.core.web.page.TableSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

/**
 * web层通用数据处理
 *
 * @author hk
 */
public class BaseController {

    /**
     * 下拉选项固定分页条数。
     */
    private static final int OPTION_PAGE_SIZE = 10;

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 注册日期转换及业务 Controller 按需声明的枚举转换。
     *
     * @param binder 请求参数绑定器
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("skipDataPermission", "*.skipDataPermission");
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            /**
             * 使用多格式解析保留请求时间，避免日期专用重载截断时分秒。
             *
             * @param text 请求中的日期字符串
             */
            @Override
            public void setAsText(String text) {
                setValue(DateUtils.parseDate((Object) text));
            }
        });
        registerEnumBinders(binder);
    }

    /**
     * 获取当前 Controller 需要绑定的枚举类型，默认不注册，业务 Controller 可按需重写。
     *
     * @return 实现基础枚举接口的枚举类型集合，不需要绑定时返回空集合
     */
    protected List<Class<? extends BaseCodeEnum>> getBindableEnumTypes() {
        return List.of();
    }

    /**
     * 为业务声明的枚举注册编码转换器，空输入转为空，未定义编码拒绝绑定。
     *
     * @param binder 请求参数绑定器
     * @throws IllegalArgumentException 声明的类型不是枚举时抛出
     */
    protected void registerEnumBinders(WebDataBinder binder) {
        for (Class<? extends BaseCodeEnum> enumType : getBindableEnumTypes()) {
            BaseCodeEnum[] values = enumType.getEnumConstants();
            if (values == null) {
                throw new IllegalArgumentException("请求参数绑定类型必须是枚举：" + enumType.getSimpleName());
            }
            binder.registerCustomEditor(enumType, new PropertyEditorSupport() {
                /**
                 * 根据基础枚举编码解析请求参数，不使用枚举常量名替代业务编码。
                 *
                 * @param text 请求中的枚举编码
                 * @throws IllegalArgumentException 编码不属于当前枚举时抛出
                 */
                @Override
                public void setAsText(String text) {
                    if (text == null || text.isBlank()) {
                        setValue(null);
                        return;
                    }
                    for (BaseCodeEnum value : values) {
                        if (value.getCode().equals(text)) {
                            setValue(value);
                            return;
                        }
                    }
                    throw new IllegalArgumentException("枚举编码不受支持：" + enumType.getSimpleName() + "=" + text);
                }
            });
        }
    }

    /**
     * 设置请求分页数据
     */
    protected void startPage() {
        PageUtils.startPage();
    }

    /**
     * 启动下拉选项固定分页查询。
     *
     * @param pageNum 页码
     * @return 规范化后的页码
     */
    protected int startOptionPage(Integer pageNum) {
        int normalizedPageNum = pageNum == null ? 1 : Math.max(pageNum, 1);
        PageHelper.startPage(normalizedPageNum, OPTION_PAGE_SIZE);
        return normalizedPageNum;
    }

    /**
     * 将数据库分页结果转换为统一下拉分页响应。
     *
     * @param sourceList PageHelper 返回的原始数据
     * @param pageNum    当前页码
     * @param converter  下拉选项转换函数
     * @param <S>        原始数据类型
     * @param <T>        选项值类型
     * @return 下拉分页响应
     */
    protected <S, T> LabelValuePage<T> getLabelValuePage(List<S> sourceList, int pageNum,
                                                         Function<S, LabelValue<T>> converter) {
        long total = new PageInfo<>(sourceList).getTotal();
        LabelValuePage<T> result = new LabelValuePage<>();
        result.setRows(sourceList.stream().map(converter).toList());
        result.setTotal(total);
        result.setPageNum(pageNum);
        result.setPageSize(OPTION_PAGE_SIZE);
        result.setHasMore((long) pageNum * OPTION_PAGE_SIZE < total);
        return result;
    }

    /**
     * 设置请求排序数据
     */
    protected void startOrderBy() {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        if (StringUtils.isNotEmpty(pageDomain.getOrderBy())) {
            String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.orderBy(orderBy);
        }
    }

    /**
     * 清理分页的线程变量
     */
    protected void clearPage() {
        PageUtils.clearPage();
    }

    /**
     * 响应请求分页数据
     */
    @SuppressWarnings({"rawtypes"})
    protected TableDataInfo getDataTable(List<?> list) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        rspData.setMsg("查询成功");
        rspData.setTotal(new PageInfo(list).getTotal());
        return rspData;
    }

    /**
     * 根据 PageHelper 原始列表构建分页响应，并向调用方返回转换后的 VO 列表。
     *
     * @param sourceList PageHelper 原始列表
     * @param voList     转换后的 VO 列表
     * @return 分页响应数据
     */
    @SuppressWarnings({"rawtypes"})
    protected TableDataInfo getDataTable(List<?> sourceList, List<?> voList) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(voList);
        rspData.setMsg("查询成功");
        rspData.setTotal(new PageInfo(sourceList).getTotal());
        return rspData;
    }

    /**
     * 返回不包含业务数据的成功结果。
     *
     * @param <T> 响应数据类型
     * @return 成功结果
     */
    public <T> AjaxResult<T> success() {
        return AjaxResult.success();
    }

    /**
     * 返回仅包含消息、不包含业务数据的成功结果。
     *
     * @param message 成功消息
     * @param <T>     响应数据类型
     * @return 成功结果
     */
    public <T> AjaxResult<T> success(String message) {
        return AjaxResult.success(message, null);
    }

    /**
     * 返回包含指定业务数据的成功结果。
     *
     * @param data 业务数据
     * @param <T>  响应数据类型
     * @return 成功结果
     */
    public <T> AjaxResult<T> success(T data) {
        return AjaxResult.success(data);
    }

    /**
     * 返回不包含业务数据的失败结果。
     *
     * @param <T> 响应数据类型
     * @return 失败结果
     */
    public <T> AjaxResult<T> error() {
        return AjaxResult.error();
    }

    /**
     * 返回仅包含消息、不包含业务数据的失败结果。
     *
     * @param message 失败消息
     * @param <T>     响应数据类型
     * @return 失败结果
     */
    public <T> AjaxResult<T> error(String message) {
        return AjaxResult.error(message);
    }

    /**
     * 返回仅包含消息、不包含业务数据的警告结果。
     *
     * @param message 警告消息
     * @param <T>     响应数据类型
     * @return 警告结果
     */
    public <T> AjaxResult<T> warn(String message) {
        return AjaxResult.warn(message);
    }

    /**
     * 响应返回结果
     *
     * @param rows 影响行数
     * @return 操作结果
     */
    protected <T> AjaxResult<T> toAjax(int rows) {
        return rows > 0 ? AjaxResult.success() : AjaxResult.error();
    }

    /**
     * 响应返回结果
     *
     * @param result 结果
     * @return 操作结果
     */
    protected <T> AjaxResult<T> toAjax(boolean result) {
        return result ? success() : error();
    }
}
