package com.cto.llm.core.prompt;

import java.util.Map;

public interface Prompt {
    
    String render();
    
    String render(Map<String, Object> variables);
    
    String getTemplate();
}
