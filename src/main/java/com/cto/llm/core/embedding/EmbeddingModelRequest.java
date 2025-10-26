package com.cto.llm.core.embedding;

import java.util.List;

import com.cto.llm.core.model.request.ModelRequest;

public interface EmbeddingModelRequest extends ModelRequest {
    
    List<String> getTexts();
}
