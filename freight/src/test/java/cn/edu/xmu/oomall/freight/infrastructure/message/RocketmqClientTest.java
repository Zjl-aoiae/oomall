package cn.edu.xmu.oomall.freight.infrastructure.message;

import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.freight.ShopTestApplication;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.Message;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * RocketmqClient 测试
 */
@SpringBootTest(classes = ShopTestApplication.class)
public class RocketmqClientTest {

    @Autowired
    private RocketmqClient rocketmqClient;

    @MockitoBean
    private RocketMQTemplate rocketMQTemplate;

    private UserToken testUser;

    @BeforeEach
    void setUp() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        testUser = UserToken.builder()
                .id(1L)
                .name("testUser")
                .departId(1L)
                .userLevel(1)
                .expireTime(expire)
                .build();
    }

    /**
     * 测试发送删除模板消息
     */
    @Test
    void testSendDelTemplateMsg() {
        Long shopId = 1L;
        Long templateId = 100L;

        // 执行方法
        rocketmqClient.sendDelTemplateMsg(testUser, shopId, templateId);

        // 验证消息被发送
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(rocketMQTemplate, times(1)).sendMessageInTransaction(
                eq("Del-Template"),
                messageCaptor.capture(),
                isNull()
        );

        // 验证消息内容
        Message<?> sentMessage = messageCaptor.getValue();
        assertNotNull(sentMessage);
        String payload = (String) sentMessage.getPayload();
        assertTrue(payload.contains("'shopId':1"));
        assertTrue(payload.contains("'id':100"));
        
        // 验证消息头包含用户信息
        Object headerUser = sentMessage.getHeaders().get("user");
        assertEquals(testUser, headerUser);
    }

    /**
     * 测试发送删除模板消息 - null用户
     */
    @Test
    void testSendDelTemplateMsgWithNullUser() {
        Long shopId = 1L;
        Long templateId = 100L;

        // 执行方法，即使user为null也应该能发送消息
        rocketmqClient.sendDelTemplateMsg(null, shopId, templateId);

        // 验证消息被发送
        verify(rocketMQTemplate, times(1)).sendMessageInTransaction(
                eq("Del-Template"),
                any(Message.class),
                isNull()
        );
    }
}
