package com.hk.common.snapshot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 消费方整体数据的基础类型，允许各业务仅声明自己关心的远程字段。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class BaseCalculationData {
}
