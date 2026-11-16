package com.hk.common.core.utils.bean;

import java.util.List;

/**
 * 实体、DTO 与 VO 模型之间的通用转换接口。
 *
 * @param <E> 实体类型
 * @param <D> DTO 类型
 * @param <V> VO 类型
 * @author hk
 * @date 2026-08-26 11:08:39
 */
public interface BaseConvert<E, D, V> {

    D toDto(E entity);

    List<D> toDtoList(List<E> entityList);

    E toEntity(D dto);

    List<E> toEntityList(List<D> dtoList);

    V toVo(E entity);

    List<V> toVoList(List<E> entityList);

    E toEntityFromVo(V vo);

    List<E> toEntityListFromVoList(List<V> voList);

    V toVoFromDto(D dto);

    List<V> toVoListFromDtoList(List<D> dtoList);

    D toDtoFromVo(V vo);

    List<D> toDtoListFromVoList(List<V> voList);
}
