//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.payment.domain.bo.Account;
import cn.edu.xmu.oomall.payment.domain.bo.RefundTrans;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;

import cn.edu.xmu.oomall.payment.infrastructure.mapper.RefundTransPoMapper;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.RefundTransPo;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;


import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfo;

@Repository
@Slf4j
public class RefundTransRepository{
    private final PayTransRepostory payTransRepostory;
    private final RefundTransPoMapper refundTransPoMapper;
    private final AccountRepository accountRepository;
    private final PayAdaptorFactory factory;

    /**
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    @Autowired
    @Lazy
    public RefundTransRepository(PayTransRepostory payTransRepostory, RefundTransPoMapper refundTransPoMapper, AccountRepository accountRepository, PayAdaptorFactory factory) {
        this.payTransRepostory = payTransRepostory;
        this.refundTransPoMapper = refundTransPoMapper;
        this.accountRepository = accountRepository;
        this.factory = factory;
    }

    /**
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    private RefundTrans build(RefundTransPo po) {
        RefundTrans ret;
        ret = CloneFactory.copy(new RefundTrans(), po);
        ret.setPayTransRepostory(this.payTransRepostory);
        ret.setAccountRepository(this.accountRepository);
        ret.setRefundTransRepository(this);
        ret.setPayAdaptor(this.factory);
        return ret;
    }

    /**
     * 根据支付交易的id，查找对应的退款交易
     *
     * @param id 支付交易id
     * @param page 页
     * @param pageSize 每页数目
     * @return 退款交易对象， 无则返回null
     * @author Ming Qiu
     * <p>
     * date: 2022-11-06 21:56
     */
    public PageInfo<RefundTrans> retrieveByPayTransId(Long id, Integer page, Integer pageSize) {
        Pageable pageable = PageRequest.of(page -1 , pageSize);
        Page<RefundTransPo> ret = this.refundTransPoMapper.findByPayTransId(id, pageable);
        return transferToPageInfo(ret, (RefundTransPo po) -> this.build(po));
    }

    /**
     * 根据id返回退款交易对象
     *
     * @param id     退款id】
     * @param shopId 店铺id
     * @return
     * @throws BusinessException 无此对象
     * @author Ming Qiu
     * <p>
     * date: 2022-11-06 23:27
     */
    public RefundTrans findById(Long shopId, Long id) {
        Assert.notNull(shopId, "findById: shopId should not be null");
        Assert.notNull(id, "findById: id should not be null");
        RefundTransPo po = this.findPo(id);
        this.validateObj(shopId, po);
        return build(po);
    }

    /**
     * 查询退款交易
     * @param accountIds 支付渠道
     * @param transNo 渠道交易号
     * @param beginTime 交易时间起
     * @param endTime 交易时间止
     * @param status 状态
     * @return
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    public PageInfo<RefundTrans> retrieveByAccountIdAndTransNo(List<Long> accountIds, String transNo, Instant beginTime, Instant endTime, Byte status, Integer page, Integer pageSize) {
        //根据支付完成时间来筛选交易

        // 处理空列表情况
        if (accountIds == null || accountIds.isEmpty()) {
            throw new BusinessException(cn.edu.xmu.oomall.payment.model.PaymentReturnNo.CHANNEL_INVALID, "Channel invalid or no accounts found");
        }

        Specification<RefundTransPo> spec = ((root, query, criteriaBuilder) -> {
            List<Predicate> list = new ArrayList<>();
            if (Objects.nonNull(transNo)) {
                list.add(criteriaBuilder.equal(root.get("transNo"), transNo));
            }
            if (Objects.nonNull(status)) {
                list.add(criteriaBuilder.equal(root.get("status"), status.byteValue()));
            }
            if (Objects.nonNull(beginTime)) {
                list.add(criteriaBuilder.greaterThanOrEqualTo(root.get("gmtCreate"), beginTime));
            }
            if (Objects.nonNull(endTime)) {
                list.add(criteriaBuilder.lessThanOrEqualTo(root.get("gmtCreate"), endTime));
            }
            list.add(root.get("accountId").in(accountIds));
            Predicate[] predicates = list.toArray(new Predicate[0]);
            return  criteriaBuilder.and(predicates);
        });
        Pageable pageable = PageRequest.of(page -1 , pageSize);
        Page<RefundTransPo> ret = this.refundTransPoMapper.findAll(spec, pageable);

        return transferToPageInfo(ret, (RefundTransPo po) -> this.build(po));
    }

    /**
     * 查询退款交易
     * @param channelId 支付渠道id
     * @param transNo 渠道交易号
     * @param beginTime 交易时间起
     * @param endTime 交易时间止
     * @param status 状态
     * @return
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    /**
     * 查询退款交易
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    public PageInfo<RefundTrans> retrieveByChannelIdAndTransNo(Long channelId, String transNo, Instant beginTime, Instant endTime, Byte status, Integer page, Integer pageSize) {
        // 1. 获取该渠道下的所有账户
        List<Account> accounts = this.accountRepository.findByChannelId(channelId);
        // 2. 校验账户列表
        if (accounts == null || accounts.isEmpty()) {
            throw new BusinessException(cn.edu.xmu.oomall.payment.model.PaymentReturnNo.CHANNEL_INVALID,
                    String.format("Channel with id %d not found or has no accounts", channelId));
        }
        // 3. 提取 ID 列表
        List<Long> accountIds = accounts.stream()
                .map(Account::getId)
                .collect(Collectors.toList());
        return this.retrieveByAccountIdAndTransNo(accountIds, transNo, beginTime, endTime, status, page, pageSize);
    }


    /**
     * @author shitijian
     */
    public void update(RefundTrans obj) {
        Assert.notNull(obj, "update: RefundTrans obj should not be null");
        Assert.notNull(obj.getId(),"update: RefundTrans obj id should not be null");
        RefundTransPo oldPo = this.findPo(obj.getId());

        RefundTransPo po = CloneFactory.copyNotNull(oldPo, obj);
        UserToken user = UserContext.getLoginUser();
        po.setModifier(user.getName());
        po.setGmtModified(Instant.now());
        this.refundTransPoMapper.save(po);
    }

    /**
     * @author shitijian
     */
    public RefundTrans insert(RefundTrans trans) {
        Assert.notNull(trans, "update: RefundTrans obj should not be null");
        RefundTransPo po = CloneFactory.copyNotNull(new RefundTransPo(), trans);
        po.setId(null);
        UserToken user = UserContext.getLoginUser();
        po.setCreator(user.getName());
        po.setGmtCreate(Instant.now());
        this.refundTransPoMapper.save(po);
        trans.setId(po.getId());
        return trans;
    }

    private RefundTransPo findPo(Long id){
        return this.refundTransPoMapper.findById(id).orElseThrow(()->{
            String [] args = new String[]{"${RefundTrans.name}", id.toString()};
            return new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
                });
    }

    private void validateObj(Long shopId, RefundTransPo po){
        if (!PLATFORM.equals(shopId) && !shopId.equals(po.getShopId())){
            String[] args = new String[]{"${RefundTrans.name}", po.getId().toString(),shopId.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }
}
