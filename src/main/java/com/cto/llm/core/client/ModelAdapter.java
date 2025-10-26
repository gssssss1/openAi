package com.cto.llm.core.client;

import com.cto.llm.core.model.request.ModelRequest;
import com.cto.llm.core.model.response.ModelResponse;

public interface ModelAdapter<Req extends ModelRequest, Res extends ModelResponse> {

    Object toProviderRequest(Req modelRequest);

    Res fromProviderResponse(Object providerResponse);

    String getProviderName();
}
