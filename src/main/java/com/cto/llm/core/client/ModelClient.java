package com.cto.llm.core.client;

import com.cto.llm.core.model.request.ModelRequest;
import com.cto.llm.core.model.response.ModelResponse;
import com.cto.llm.core.observability.ModelObserver;
import com.cto.llm.core.retry.RetryStrategy;
import com.cto.llm.core.streaming.StreamHandler;

public interface ModelClient<Req extends ModelRequest, Res extends ModelResponse> {

    Res execute(Req request);

    void executeStream(Req request, StreamHandler<Res> handler);

    void addObserver(ModelObserver observer);

    void removeObserver(ModelObserver observer);

    void setRetryStrategy(RetryStrategy retryStrategy);

    RetryStrategy getRetryStrategy();

    ClientConfig getConfig();

    void close();
}

