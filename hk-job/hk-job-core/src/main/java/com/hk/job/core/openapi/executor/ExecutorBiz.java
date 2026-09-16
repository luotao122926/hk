package com.hk.job.core.openapi.executor;

import com.hk.job.core.openapi.executor.dto.*;
import com.xxl.tool.response.Response;

/**
 * Created by xuxueli on 17/3/1.
 */
public interface ExecutorBiz {

    /**
     * beat
     *
     * @return response
     */
    Response<String> beat();

    /**
     * idle beat
     *
     * @param idleBeatRequest idleBeatRequest
     * @return response
     */
    Response<String> idleBeat(IdleBeatRequest idleBeatRequest);

    /**
     * run
     *
     * @param triggerRequest triggerRequest
     * @return response
     */
    Response<String> trigger(TriggerRequest triggerRequest);

    /**
     * kill
     *
     * @param killRequest killRequest
     * @return response
     */
    Response<String> kill(KillRequest killRequest);

    /**
     * log
     *
     * @param logRequest logRequest
     * @return response
     */
    Response<LogData> log(LogRequest logRequest);

}
