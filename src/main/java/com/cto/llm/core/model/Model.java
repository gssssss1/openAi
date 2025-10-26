package com.cto.llm.core.model;

import com.cto.llm.core.model.request.ModelRequest;
import com.cto.llm.core.model.response.ModelResponse;
import com.cto.llm.core.streaming.StreamHandler;

public interface Model<Req extends ModelRequest, Res extends ModelResponse> {

    Res call(Req request);

    void stream(Req request, StreamHandler<Res> streamHandler);
}

