package com.king.langchain4j.assistent;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
//根据id隔离记忆
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "ollamaChatModel",
        chatMemoryProvider = "chatMemoryProvider"
)
public interface SeparateMemoryAssistant {
    String chat(@MemoryId int memoryId, @UserMessage String userMessage);
}
