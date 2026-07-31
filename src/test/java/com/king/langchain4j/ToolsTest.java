
package com.king.langchain4j;


import com.king.langchain4j.assistent.SeparateMemoryAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ToolsTest {

    @Autowired
    private SeparateMemoryAssistant separateMemoryAssistant;

    @Test
    public void testCalculatorTools() {
        String answer = separateMemoryAssistant.chat(1, "1+2等于几，475695037565的平方根是多 少？");
        //答案：3，689706.4865
        System.out.println(answer);
    }
}
