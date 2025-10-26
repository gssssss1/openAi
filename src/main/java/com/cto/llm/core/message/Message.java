package com.cto.llm.core.message;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface Message {

    MessageRole getRole();

    Object getContent();

    Optional<List<MessageContent>> getContentParts();

    Map<String, Object> getMetadata();
}

