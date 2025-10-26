package com.cto.llm.core.client;

import java.time.Duration;

public interface ClientConfig {

    String getApiKey();

    String getBaseUrl();

    Duration getTimeout();

    int getMaxRetries();

    String getModelName();
}
