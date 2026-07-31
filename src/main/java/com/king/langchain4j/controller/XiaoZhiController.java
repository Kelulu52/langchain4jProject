package com.king.langchain4j.controller;

import com.king.langchain4j.assistent.XiaoZhiAgent;
import com.king.langchain4j.bean.ChatForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Tag(name="小智助手")
@RestController
@RequestMapping("/xiaozhi")
public class XiaoZhiController {
    @Autowired
    private XiaoZhiAgent xiaoZhiAgent;
    @Operation(summary = "对话")
    @PostMapping(value = "/chat",produces = "text/stream;charset=utf-8")
    public Flux<String> chat(@RequestBody ChatForm form) {
        return xiaoZhiAgent.chat(form.getMemoryId(), form.getMessage());
    }
}
