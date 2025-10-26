package com.cto.llm.core.model.response;

import com.cto.llm.core.result.Result;
import com.cto.llm.core.result.ResultMetadata;

public interface ModelResponse {
    
    Result getResult();
    
    ResultMetadata getMetadata();
}
