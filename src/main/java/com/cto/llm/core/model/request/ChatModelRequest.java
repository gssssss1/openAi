package com.cto.llm.core.model.request;

import java.util.List;

import com.cto.llm.core.message.Message;

public interface ChatModelRequest extends ModelRequest {
    
    List<Message> getMessages();
}
