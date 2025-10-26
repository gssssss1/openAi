package com.cto.llm.core.registry;

import java.util.Map;

public interface ModelRegistration {

    String getName();

    String getProvider();

    String getModelType();

    Map<String, Object> getMetadata();

    int getPriority();

    boolean isEnabled();
}
