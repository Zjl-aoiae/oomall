package cn.edu.xmu.oomall.payment.application;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.payment.application.vo.FullAccountVo;
import cn.edu.xmu.oomall.payment.application.vo.SimpleAccountVo;
import cn.edu.xmu.oomall.payment.domain.ChannelRepository;
import cn.edu.xmu.oomall.payment.domain.AccountRepository;
import cn.edu.xmu.oomall.payment.domain.bo.Channel;
import cn.edu.xmu.oomall.payment.domain.bo.Account;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfoList;
import static java.lang.Math.min;

/**
 *
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
public class ChannelService {
    private final ChannelRepository channelRepository;
    private final AccountRepository accountRepository;
    private final RedisUtil redisUtil;

    /**
     * 有效支付渠道
     * @param channelId 支付渠道ID
     * @param user 登录用户
     */
    public void validChannel(Long channelId, UserToken user){
        Channel channel = this.channelRepository.findById(channelId);
        String key = channel.valid(user);
        this.redisUtil.del(key);
    }

    /**
     * 无效支付渠道
     * @param channelId 支付渠道ID
     * @param user 登录用户
     */
    public void invalidChannel(Long channelId, UserToken user){
        Channel channel = this.channelRepository.findById(channelId);
        String key = channel.invalid(user);
        this.redisUtil.del(key);
    }


    /**
     * 获得有效的支付渠道
     * @param shopId 商铺Id
     * @param page 页码
     * @param pageSize 页大小
     */
    public PageInfo<FullAccountVo> retrieveValidAccount(Long shopId, Integer page, Integer pageSize){
        //获得所有的Account，再判断Account和Channel的状态是否都有效
        List<Account> accounts = this.accountRepository.retrieveByShopId(shopId).stream()
                    .filter(account -> account.getStatus().equals(Account.VALID) && account.getChannel().getStatus().equals(Channel.VALID))
                    .skip(pageSize * (page - 1)).limit(page*pageSize).collect(Collectors.toList());

        PageInfo<FullAccountVo> pageVo = transferToPageInfoList(accounts, page, pageSize, ( a) -> CloneFactory.copyNotNull(new FullAccountVo(), a));
        return pageVo;
    }

    /**
     * 获得商铺的所有支付渠道(有效和无效)
     *
     * @param shopId 商户id
     * @param page 页码
     * @param pageSize 页大小
     * @return
     * @Modifier 37720222205040
     */
    public PageInfo<FullAccountVo> retrieveAccount(Long shopId, Integer page, Integer pageSize) {
        List<Account> accountList = this.accountRepository.retrieveByShopId(shopId);
        return transferToPageInfoList(
                accountList.subList((page -1)*pageSize, min(page*pageSize,accountList.size())),page, pageSize,(o) -> CloneFactory.copyNotNull(new FullAccountVo(), o));
    }

    /**
     * 签约支付渠道
     * @param id 商户id
     * @param account 商户渠道对象
     * @return
     */
    public SimpleAccountVo createAccount(Long id, Account account){
        Channel channel = this.channelRepository.findById(id);
        Account  newAccount = channel.createAccount(account);
        return CloneFactory.copy(new SimpleAccountVo(), newAccount);
    }

    /**
     * 查询商铺的某一收款账号
     * @param shopId 商户id
     * @param id 渠道id
     * @return
     */
    public FullAccountVo findAccountById(Long shopId, Long id){
        Account account = this.accountRepository.findById(shopId, id);
        return CloneFactory.copyNotNull(new FullAccountVo(), account);
    }

    /**
     *解约店铺的账户
     * @param shopId 商铺id
     * @param id 渠道id
     */
    public void cancelAccount(Long shopId, Long id){
        //先找到account，判断是否存在和有效
        Account account = this.accountRepository.findById(shopId, id);
        String key = account.cancel();
        this.redisUtil.del(key);
    }

    /**
     * 有效商铺收款账号
     * @param shopId 商铺id
     * @param id 商铺收款账号id
     */
    public void validAccount(Long shopId, Long id){
        Account account = this.accountRepository.findById(shopId, id);
        String key = account.valid();
        this.redisUtil.del(key);
    }

    /**
     * 无效商铺收款账号
     * @param shopId 商铺id
     * @param id 商铺收款账号id
     */
    public void invalidAccount(Long shopId, Long id){
        Account account = this.accountRepository.findById(shopId, id);
        String key = account.invalid();
        this.redisUtil.del(key);
    }
}

