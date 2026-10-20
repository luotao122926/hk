package com.hk.job.core.openapi.admin.dto;

import java.io.Serializable;
import java.util.List;

public class CallbackRequest implements Serializable {
    private List<CallbackData> callbackList;

    public CallbackRequest() {
    }

    public CallbackRequest(List<CallbackData> callbackList) {
        this.callbackList = callbackList;
    }

    public List<CallbackData> getCallbackList() {
        return callbackList;
    }

    public void setCallbackList(List<CallbackData> callbackList) {
        this.callbackList = callbackList;
    }

    @Override
    public String toString() {
        return "CallbackRequest{" +
                "callbackList=" + callbackList +
                '}';
    }

}
