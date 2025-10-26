package com.cto.llm.core.result;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public interface GenerationInfo {

    Optional<String> getFinishReason();

    Optional<String> getStopSequence();

    Optional<Instant> getStartedAt();

    Optional<Instant> getCompletedAt();

    Map<String, Object> getAdditionalDetails();
}
