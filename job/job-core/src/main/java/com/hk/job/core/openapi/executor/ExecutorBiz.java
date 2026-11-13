package com.hk.job.core.openapi.executor;

import com.hk.job.core.openapi.executor.dto.IdleBeatRequest;
import com.hk.job.core.openapi.executor.dto.KillRequest;
import com.hk.job.core.openapi.executor.dto.LogData;
import com.hk.job.core.openapi.executor.dto.LogRequest;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.core.openapi.executor.dto.*;

/**
 * Created by xuxueli on 17/3/1.
 */
public interface ExecutorBiz {

    /**
     * beat
     *
     * @return response
     */
    AjaxResult<String> beat();

    /**
     * idle beat
     *
     * @param idleBeatRequest idleBeatRequest
     * @return response
     */
    AjaxResult<String> idleBeat(IdleBeatRequest idleBeatRequest);

    /**
     * run
     *
     * @param triggerRequest triggerRequest
     * @return response
     */
    AjaxResult<String> trigger(TriggerRequest triggerRequest);

    /**
     * kill
     *
     * @param killRequest killRequest
     * @return response
     */
    AjaxResult<String> kill(KillRequest killRequest);

    /**
     * log
     *
     * @param logRequest logRequest
     * @return response
     */
    AjaxResult<LogData> log(LogRequest logRequest);

}
