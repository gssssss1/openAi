package com.cto.llm.core.conversation;

import java.util.List;

import com.cto.llm.core.message.Message;

public interface ConversationMemory {

    void append(String conversationId, Message message);

    void appendAll(String conversationId, List<Message> messages);

    List<Message> getHistory(String conversationId);

    List<Message> getHistory(String conversationId, int limit);

    void clear(String conversationId);

    int getTokenLimit();

    void setTokenLimit(int tokenLimit);

    StorageStrategy getStorageStrategy();

    void setStorageStrategy(StorageStrategy strategy);

    List<Message> getContextWindow(String conversationId, int tokenLimit, TokenCounter tokenCounter);
}
