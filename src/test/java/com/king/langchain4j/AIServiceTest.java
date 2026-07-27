package com.king.langchain4j;

import com.king.langchain4j.assistent.Assistent;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.spring.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class AIServiceTest {
    @Autowired
    private OllamaChatModel ollamaChatModel;
    @Autowired
    private Assistent assistent;
    @Test
    public void testAIService() {
        Assistent assistent = AiServices.create(Assistent.class, ollamaChatModel);
        System.out.println(assistent.chat("你是谁"));
    }
    @Test
    public void testAIService2() {

        System.out.println(assistent.chat("你是谁"));
    }
}
