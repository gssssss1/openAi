package com.cto.llm.core.observability;

import java.util.Map;

public interface ObservabilityData {

    Map<String, Object> getMetrics();

    Map<String, Object> getAttributes();

    TraceContext getTraceContext();
}
