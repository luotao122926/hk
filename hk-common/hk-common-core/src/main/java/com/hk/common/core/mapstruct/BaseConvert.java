package com.hk.common.core.mapstruct;

import java.util.List;

/**
 * Common conversions between entity, DTO and VO models.
 *
 * @param <E> entity type
 * @param <D> DTO type
 * @param <V> VO type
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
