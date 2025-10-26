package com.cto.llm.core.observability;

import com.cto.llm.core.model.request.ModelRequest;
import com.cto.llm.core.model.response.ModelResponse;

public interface ModelObserver {

    void onRequest(ModelRequest request);

    void onRequest(ModelRequest request, TraceContext context);

    void onResponse(ModelResponse response);

    void onResponse(ModelResponse response, TraceContext context);

    void onError(ModelRequest request, Throwable throwable);

    void onError(ModelRequest request, Throwable throwable, TraceContext context);

    ObservabilityData collectMetrics();
}

