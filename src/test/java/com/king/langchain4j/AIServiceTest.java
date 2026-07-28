package com.king.langchain4j;

import com.king.langchain4j.assistent.Assistant;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class AIServiceTest {
    @Autowired
    private OllamaChatModel ollamaChatModel;
    @Autowired
    private Assistant assistant;
    @Test
    public void testAIService() {
        Assistant assistant = AiServices.create(Assistant.class, ollamaChatModel);
        System.out.println(assistant.chat("你是谁"));
    }
    @Test
    public void testAIService2() {

        System.out.println(assistant.chat("你是谁"));
    }
}
