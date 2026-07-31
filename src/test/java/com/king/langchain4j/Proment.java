package com.king.langchain4j;

import com.king.langchain4j.assistent.SeparateMemoryAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class Proment {
    @Autowired
    private SeparateMemoryAssistant separateMemoryAssistant;
    @Test
    public void test() {
        System.out.println(separateMemoryAssistant.chat(2,"今天日期是多少？"));
    }

    @Test
    public void test2() {
        String username = "王小二";
        int age = 18;

        String answer = separateMemoryAssistant.chat2(3, "我是谁, 我多大了", username, age);
        System.out.println(answer);
    }
}
