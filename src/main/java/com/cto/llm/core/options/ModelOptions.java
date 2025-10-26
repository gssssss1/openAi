package com.cto.llm.core.options;

import java.util.Map;

public interface ModelOptions {
    
    Double getTemperature();
    
    Double getTopP();
    
    Integer getMaxTokens();
    
    Map<String, Object> getAdditionalOptions();
}
