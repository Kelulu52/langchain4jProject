package com.king.langchain4j.assistent;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
//根据id隔离记忆
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "ollamaChatModel",
        chatMemoryProvider = "chatMemoryProvider",
        tools = "calculatorTools"
)
public interface SeparateMemoryAssistant {
    @SystemMessage(fromResource = "prompt.txt")
    String chat(@MemoryId int memoryId, @UserMessage String userMessage);
    @SystemMessage(fromResource = "prompt2.txt")
    String chat2(
            @MemoryId int memoryId,
            @UserMessage String userMessage,
            @V("username") String username,
            @V("age") int age
    );
}
