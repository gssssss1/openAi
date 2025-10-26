package com.cto.llm.core.observability;

import java.util.Map;
import java.util.Optional;

public interface TraceContext {

    String getTraceId();

    Optional<String> getParentId();

    Map<String, String> getAttributes();
}
