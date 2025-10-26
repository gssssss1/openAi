package com.cto.llm.core.streaming;

import com.cto.llm.core.model.request.ModelRequest;
import com.cto.llm.core.model.response.ModelResponse;

public interface StreamHandler<T> {
    
    void onStart(ModelRequest request);
    
    void onChunk(T chunk);
    
    void onComplete(ModelResponse response);
    
    void onError(ModelRequest request, Throwable throwable);
}
