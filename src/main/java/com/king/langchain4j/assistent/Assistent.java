package com.king.langchain4j.assistent;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "ollamaChatModel")
public interface Assistent {
    String chat(String userMessage);
}
