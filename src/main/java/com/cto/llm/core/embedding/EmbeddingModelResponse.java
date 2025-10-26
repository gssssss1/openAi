package com.cto.llm.core.embedding;

import java.util.List;

import com.cto.llm.core.model.response.ModelResponse;

public interface EmbeddingModelResponse extends ModelResponse {
    
    List<float[]> getEmbeddings();
}
