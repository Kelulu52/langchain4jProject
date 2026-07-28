package com.king.langchain4j;

import com.king.langchain4j.bean.ChatMessages;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@SpringBootTest
public class MongoCRUDTest {
    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 插入文档
     */
//    @Test
//    public void testInsert() {
//        mongoTemplate.insert(new ChatMessages(1L, "聊天记录"));
//    }
    @Test
    public void testInsert2() {
        ChatMessages chatMessages = new ChatMessages();
        chatMessages.setContent("聊天记录列表");
        mongoTemplate.insert(chatMessages);
    }
    @Test
    public void testFindById() {
        ChatMessages chatMessages = mongoTemplate.findById("6a68190ed4f1ae02d96dbd46", ChatMessages.class);
        System.out.println(chatMessages);
    }
    @Test
    public void testUpdate() {
        Criteria criteria = Criteria.where("_id").is("6a68190ed4f1ae02d96dbd46");
        Query query = new Query(criteria);
        Update update = new Update();
        update.set("content", "<UNK>");
        //addorUpdate
        mongoTemplate.upsert(query, update, ChatMessages.class);
    }
    @Test
    public void testDelete() {
        Criteria id = Criteria.where("_id").is("6a68190ed4f1ae02d96dbd46");
        Query query = new Query(id);
        mongoTemplate.remove(query, ChatMessages.class);
    }
}
