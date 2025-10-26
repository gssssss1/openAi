package com.cto.llm.core.result;

import java.util.Map;

public interface ResultContent {

    ResultType getType();

    Object getData();

    String getMimeType();

    Map<String, Object> getMetadata();
}
