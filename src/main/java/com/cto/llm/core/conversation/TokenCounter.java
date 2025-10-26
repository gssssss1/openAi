package com.cto.llm.core.conversation;

import java.util.List;

import com.cto.llm.core.message.Message;

public interface TokenCounter {

    int countTokens(List<Message> messages);
}
