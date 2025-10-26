package com.cto.llm.core.prompt;

public interface PromptTemplate extends Prompt {
    
    String getName();
    
    String getFormat();
}
