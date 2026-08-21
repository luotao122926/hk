package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.domain.Tool;

import java.util.List;

/**
 * 宸ュ叿淇℃伅鏁版嵁璁块棶鎺ュ彛銆? *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
public interface ToolMapper extends BatchMapper<Tool> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ宸ュ叿淇℃伅鍒楄〃銆?     *
     * @param tool 鏌ヨ鏉′欢
     * @return 宸ュ叿淇℃伅鍒楄〃
     */
    List<Tool> selectToolList(Tool tool);

    /**
     * 鏍规嵁宸ュ叿浠ｇ爜鏌ヨ宸ュ叿淇℃伅銆?     *
     * @param toolCode 宸ュ叿浠ｇ爜
     * @return 宸ュ叿淇℃伅锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    Tool selectByToolCode(String toolCode);
}
