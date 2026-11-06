package com.hk.system.resource.domain.vo;

import com.hk.system.resource.domain.Btn;
import lombok.Getter;
import lombok.Setter;

/**
 * 按钮定义视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class BtnVO extends Btn {

    /**
     * 所属页面。
     */
    private PageVO page;
}
