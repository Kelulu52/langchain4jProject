package com.king.langchain4j.config;

import com.king.langchain4j.store.MongoChatMemoryStore;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeparateMemoryAssistantConfig {
    @Autowired
    private MongoChatMemoryStore chatMemoryStore;
    @Bean
    public ChatMemoryProvider chatMemoryProvider (){
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(10)
                //.chatMemoryStore(new InMemoryChatMemoryStore()) //切换hashMap存储方式
                .chatMemoryStore(chatMemoryStore)
                .build();
    }
}
