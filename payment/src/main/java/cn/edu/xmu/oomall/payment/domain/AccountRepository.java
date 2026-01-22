//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.payment.domain.bo.Account;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.AccountPoMapper;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.AccountPo;
import cn.edu.xmu.oomall.payment.model.PaymentReturnNo;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.MAX_RETURN;
import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 * Account的dao对象
 */
@Repository
@Slf4j
public class AccountRepository {

    private static final String ACCOUNTKEY = "A%d";
    private static final String SHOPACCOUNTKEY = "SA%d";

    @Value("${oomall.payment.account.timeout}")
    private long timeout;

    private final AccountPoMapper accountPoMapper;

    private final RedisUtil redisUtil;

    private final ChannelRepository channelRepository;

    private final PayTransRepostory payTransRepostory;

    private final PayAdaptorFactory factory;

    @Autowired
    @Lazy
    public AccountRepository(AccountPoMapper accountPoMapper, RedisUtil redisUtil, ChannelRepository channelRepository, PayTransRepostory payTransRepostory, PayAdaptorFactory factory) {
        this.accountPoMapper = accountPoMapper;
        this.redisUtil = redisUtil;
        this.channelRepository = channelRepository;
        this.payTransRepostory = payTransRepostory;
        this.factory = factory;
    }


    /**
     * 获得bo对象
     *
     * @param po
     * @param redisKey
     * @return
     * @author Ming Qiu
     * <p>
     * date: 2022-11-20 11:46
     */
    private Account build(AccountPo po, Optional<String> redisKey) {
        Account ret = CloneFactory.copy(new Account(), po);
        redisKey.ifPresent(key -> redisUtil.set(key, ret, timeout));
        this.build(ret);
        return ret;
    }

    /**
     * 把bo中设置dao
     *
     * @param bo
     * @author Ming Qiu
     * <p>
     * date: 2022-11-20 11:46
     */
    private Account build(Account bo) {
        bo.setAccountRepository(this);
        bo.setChannelRepository(this.channelRepository);
        bo.setPayAdaptor(this.factory);
        bo.setPayTransRepostory(this.payTransRepostory);
        return bo;
    }

    /**
     * 由id获得对象
     * @param shopId 商铺id
     * @param id 商铺渠道id
     * @return 商铺渠道对象
     * <p>
     * date: 2022-11-07 0:38
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    /**
     * 2023-dgn1-006
     *
     * @author huangzian
     * 修改bug
     */
    public Account findById(Long shopId, Long id) {
        Account ret = null;
        String key = String.format(ACCOUNTKEY, id);
        ret = (Account) redisUtil.get(key);
        if (!Objects.isNull(ret)) {
            this.build(ret);
        } else {
            AccountPo po = this.findPo(id);
            this.vaildateOutScope(shopId, po);
            ret = this.build(po, Optional.of(key));
        }
        log.debug("findObjById: id = " + id + " ret = " + ret);
        return ret;
    }


    /**
     * 插入account对象
     * 修改约束名
     * Date 2024/11/23 8:45
     * @Author 37220222203851
     * @param bo   渠道信息
     */
    public Account insert(Account bo) {
        UserToken user = UserContext.getLoginUser();
        AccountPo accountPo = CloneFactory.copyNotNull(new AccountPo(), bo);
        accountPo.setCreator(user.getName());
        accountPo.setGmtCreate(Instant.now());
        accountPo.setId(null);

        try {
            this.accountPoMapper.save(accountPo);
        } catch (DataAccessException e) {
            Throwable cause = e.getCause();
            if (cause instanceof java.sql.SQLIntegrityConstraintViolationException) {
                //错误信息
                String errMsg = cause.getMessage();
                //根据约束名称定位是那个字段
                if (errMsg.indexOf("payment_account_shop_id_channel_id_uindex") != -1) {
                    String[] args = new String[]{bo.getShopId().toString(), bo.getChannelId().toString()};
                    throw new BusinessException(PaymentReturnNo.CHANNEL_EXIST, JacksonUtil.toJson(args));
                }
            }
        }
        bo.setId(accountPo.getId());
        return bo;
    }

    /**
     * 按照id更新商户收款账户
     *
     * @param account
     * @return 要删除的key
     * @author Ming Qiu
     * <p>
     * date: 2022-11-10 6:07
     */
    public String update(@NotNull  Account account) {
        Assert.notNull(account.getId(), "account id is null");
        AccountPo oldPo = this.findPo(account.getId());
        AccountPo po = CloneFactory.copyNotNull(oldPo, account);
        UserToken user = UserContext.getLoginUser();
        po.setModifier(user.getName());
        po.setGmtModified(Instant.now());
        this.accountPoMapper.save(po);

        return String.format(ACCOUNTKEY, account.getId());
    }


    /**
     * 获得商铺所有的收款账号
     *
     * @param shopId   商铺Id
     */
    public List<Account> retrieveByShopId(Long shopId){
        String key = String.format(SHOPACCOUNTKEY, shopId);
        List<Long> accountIds = (List<Long>) redisUtil.get(key);
        if (Objects.nonNull(accountIds)) {
            return accountIds.stream().map(id -> this.findById(shopId, id)).collect(Collectors.toList());
        }else {
            Pageable pageable = PageRequest.of(0, MAX_RETURN);
            List<AccountPo> accountList = this.accountPoMapper.findByShopId(shopId, pageable);
            accountIds = accountList.stream().map(AccountPo::getId).toList();
            this.redisUtil.set(key, (Serializable) accountIds, timeout);
            return accountList.stream().map(po -> this.build(po, Optional.empty())).toList();
        }
    }

    /**
     * 获得支付渠道的商铺签约的账户
     *
     * @param channelId 支付渠道Id
     * @param page      页码
     * @param pageSize  页大小
     */
    public List<Account> retrieveByChannelId(Long channelId, Integer page, Integer pageSize){
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        return this.accountPoMapper.findByChannelId(channelId, pageable).stream().map(po -> this.build(po, Optional.empty())).toList();
    }


    /**
     * 查询AccountPo
     * @param id
     * @return
     */
    private AccountPo findPo(Long id){
        return this.accountPoMapper.findById(id).orElseThrow(() ->
        {
            String[] args = new String[] {"${Account.name}", id.toString()};
            return new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        });
    }

    private void vaildateOutScope(Long shopId, AccountPo ret) throws BusinessException{
        if (!shopId.equals(ret.getShopId()) && !PLATFORM.equals(shopId)) {
            String[] args = new String[]{"${Account.name}", ret.getId().toString(), shopId.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }


    /**
     * 查找某个渠道下的所有账户 (不分页)
     * 用于内部逻辑，例如退款查询过滤
     */
    public List<Account> findByChannelId(Long channelId) {
        // 使用一个较大的 pageSize 确保查出所有
        Pageable pageable = Pageable.unpaged();
        Pageable maxPage = PageRequest.of(0, MAX_RETURN);

        return this.accountPoMapper.findByChannelId(channelId, maxPage)
                .stream()
                .map(po -> this.build(po, Optional.empty()))
                .toList();
    }
}
