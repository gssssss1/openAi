package com.cto.llm.core.image;

import java.util.List;

import com.cto.llm.core.message.MessageContent;
import com.cto.llm.core.model.request.ModelRequest;

public interface ImageModelRequest extends ModelRequest {
    
    List<MessageContent> getPromptContents();
}
