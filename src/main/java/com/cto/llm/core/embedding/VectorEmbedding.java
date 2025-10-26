package com.cto.llm.core.embedding;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface VectorEmbedding {

    String getId();

    List<Double> getValues();

    Optional<List<Double>> getNormalizedValues();

    Map<String, Object> getMetadata();
}
