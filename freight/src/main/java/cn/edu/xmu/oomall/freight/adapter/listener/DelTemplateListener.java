package cn.edu.xmu.oomall.freight.adapter.listener;

import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.freight.domain.TemplateRepository;
import cn.edu.xmu.oomall.freight.application.TemplateService;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RocketMQTransactionListener
@RequiredArgsConstructor
public class DelTemplateListener implements RocketMQLocalTransactionListener {

    private final TemplateService templateService;
    private final TemplateRepository templateRepository;

    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message msg, Object arg) {
        String body = new String((byte[]) msg.getPayload(), StandardCharsets.UTF_8);
        Long templateId = JacksonUtil.parseObject(body, "id", Long.class);
        Long shopId = JacksonUtil.parseObject(body, "shopId", Long.class);

        try {
            this.templateService.deleteTemplate(shopId, templateId);
        } catch (Exception e) {
            return RocketMQLocalTransactionState.ROLLBACK;
        }
        return RocketMQLocalTransactionState.UNKNOWN;
    }

    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message msg) {
        String body = new String((byte[]) msg.getPayload(), StandardCharsets.UTF_8);
        Long templateId = JacksonUtil.parseObject(body, "id", Long.class);
        Long shopId = JacksonUtil.parseObject(body, "shopId", Long.class);
        try {
            this.templateRepository.findById(shopId, templateId);
        }catch (Exception e) {
            return RocketMQLocalTransactionState.ROLLBACK;
        }
        return RocketMQLocalTransactionState.COMMIT;
    }
}
