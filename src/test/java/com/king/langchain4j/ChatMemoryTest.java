package com.king.langchain4j;

import com.king.langchain4j.assistent.Assistant;
import com.king.langchain4j.assistent.MemoryAssistant;
import com.king.langchain4j.assistent.SeparateMemoryAssistant;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;

@SpringBootTest
public class ChatMemoryTest {
    @Autowired
    private OllamaChatModel ollamaChatModel;
    @Autowired
    private MemoryAssistant memoryAssistant;
    @Autowired
    private SeparateMemoryAssistant separateMemoryAssistant;
    @Test
    public void testChatMemory2() {
        //第一轮对话
        UserMessage userMessage1 = UserMessage.userMessage("我是环环");
        ChatResponse chatResponse1 = ollamaChatModel.chat(userMessage1);
        AiMessage aiMessage1 = chatResponse1.aiMessage();
        //输出大语言模型的回复
        System.out.println(aiMessage1.text());
        //第二轮对话
        UserMessage userMessage2 = UserMessage.userMessage("你知道我是谁吗");
        ChatResponse chatResponse2 = ollamaChatModel.chat(Arrays.asList(userMessage1, aiMessage1, userMessage2));
        AiMessage aiMessage2 = chatResponse2.aiMessage();
        //输出大语言模型的回复
        System.out.println(aiMessage2.text());
    }
    @Test
    public void testChatMemory3() {
        MessageWindowChatMemory memory=MessageWindowChatMemory.withMaxMessages(10);
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(ollamaChatModel)
                .chatMemory(memory)
                .build();
        String answer1 = assistant.chat("我是环环");
        System.out.println(answer1);
        String answer2 = assistant.chat("我是谁");
        System.out.println(answer2);
    }
    @Test
    public void testChatMemory4() {
        String answer1 = memoryAssistant.chat("我是李白");
        System.out.println(answer1);
        String answer2 = memoryAssistant.chat("我是谁");
        System.out.println(answer2);
    }
    @Test
    public void testChatMemory5() {
        String answer1 = separateMemoryAssistant.chat(1,"我是李白");
        System.out.println(answer1);
        String answer2 = separateMemoryAssistant.chat(1,"我是谁");
        System.out.println(answer2);

        String answer3 = separateMemoryAssistant.chat(2,"我是谁");
        System.out.println(answer3);
    }

}
