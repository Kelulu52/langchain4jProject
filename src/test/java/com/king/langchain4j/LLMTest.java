package com.king.langchain4j;

import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class LLMTest {
    @Test
    public void testGPTModel() {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("http://langchain4j.dev/demo/openai/v1")
                .apiKey("demo")
                .modelName("gpt-4o-mini")
                .build();
        System.out.println(model.chat("你好"));
    }
    @Autowired
    private OpenAiChatModel model;
    @Test
    public void testSpringBoot() {
        System.out.println(model.chat("你是谁"));
    }
    @Autowired
    private OllamaChatModel ollamaModel;
    @Test
    public void testOllamaModel() {
        System.out.println(ollamaModel.chat("你是谁"));
    }
}
