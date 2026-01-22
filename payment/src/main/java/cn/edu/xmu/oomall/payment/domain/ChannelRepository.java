//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.payment.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.payment.domain.bo.Channel;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.ChannelPoMapper;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.ChannelPo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Repository
@Slf4j
public class ChannelRepository {
    public static final String KEY = "C%d";

    private final RedisUtil redisUtil;
    private final ChannelPoMapper channelPoMapper;
    private final AccountRepository accountRepository;
    private final PayAdaptorFactory factory;

    @Autowired
    @Lazy
    public ChannelRepository(RedisUtil redisUtil, ChannelPoMapper channelPoMapper, AccountRepository accountRepository, PayAdaptorFactory factory) {
        this.redisUtil = redisUtil;
        this.channelPoMapper = channelPoMapper;
        this.accountRepository = accountRepository;
        this.factory = factory;
    }

    private Channel build(ChannelPo po, Optional<String> redisKey) {
        Channel channel = CloneFactory.copy(new Channel(), po);
        //永不过期
        redisKey.ifPresent(key -> redisUtil.set(key, channel, -1));
        this.build(channel);
        return channel;
    }

    private Channel build(Channel bo) {
        bo.setAccountRepository(this.accountRepository);
        bo.setChannelRepository(this);
        bo.setPayAdaptor(this.factory);
        return bo;
    }

    /**
     * 按照主键获得对象
     *
     * @param id
     * @return
     * @throws RuntimeException
     * @author Ming Qiu
     * <p>
     * date: 2022-11-20 11:44
     */
    public Channel findById(Long id) {
        log.debug("findObjById: id = {}", id);
        String key = String.format(KEY, id);
        Channel channel = (Channel) redisUtil.get(key);
        if (Objects.nonNull(channel)) {
            this.build(channel);
            return channel;
        } else {
            ChannelPo po = this.findPo(id);
            return this.build(po, Optional.of(key));
        }
    }


    /**
     * 更新支付渠道的状态
     *
     * @param channel channel对象
     */
    public String save(Channel channel) {
        Assert.notNull(channel, "save:channel can not be null");
        Assert.notNull(channel.getId(), "save:channel id can not be null");
        UserToken user = UserContext.getLoginUser();
        ChannelPo oldPo = this.findPo(channel.getId());
        ChannelPo po = CloneFactory.copyNotNull(oldPo, channel);
        if (user != null) {
            po.setModifier(user.getName());
        }
        po.setGmtModified(Instant.now());
        this.channelPoMapper.save(po);
        return String.format(ChannelRepository.KEY, po.getId());
    }

    private ChannelPo findPo(Long id){
        return this.channelPoMapper.findById(id).orElseThrow(() ->{
            String[] args = new String[] {"${Channel.name}", id.toString()};
            return new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        });
    }
}
