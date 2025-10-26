package com.cto.llm.core.message;

import java.util.Map;

public interface MessageContent {

    MessageContentType getType();

    Object getData();

    String getMimeType();

    Map<String, Object> getMetadata();
}
