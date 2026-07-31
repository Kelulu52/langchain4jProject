package com.king.langchain4j.tools;
 
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import org.springframework.stereotype.Component;
 
@Component
public class CalculatorTools {

    @Tool(name = "加法",value = "将参数a和b相加返回运算结果")
    double sum(
            @ToolMemoryId int memoryId, 
            @P(value = "加数1",required = true) double a,
            double b) {
        System.out.println("调用加法运算");
        return a + b;
    }

    @Tool("平方根计算")
    double squareRoot(double x) {
        System.out.println("调用平方根运算");
        return Math.sqrt(x);
    }
}