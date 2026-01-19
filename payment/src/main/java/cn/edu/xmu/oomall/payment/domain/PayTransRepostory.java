//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.payment.domain.bo.PayTrans;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.PayTransPoMapper;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.PayTransPo;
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
import java.util.Optional;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfo;

@Repository
@Slf4j
public class PayTransRepostory {

    private final AccountRepository accountRepository;
    private final RefundTransRepository refundTransRepository;
    private final PayTransPoMapper payTransPoMapper;
    private final PayAdaptorFactory factory;

    @Autowired
    @Lazy
    public PayTransRepostory(AccountRepository accountRepository, RefundTransRepository refundTransRepository, PayTransPoMapper payTransPoMapper, PayAdaptorFactory factory) {
        this.accountRepository = accountRepository;
        this.refundTransRepository = refundTransRepository;
        this.payTransPoMapper = payTransPoMapper;
        this.factory = factory;
    }

    /**
    *增加缺失的ledgerDao
    *@Author 37220222203851
    */
    private PayTrans build(PayTransPo po) {
        PayTrans ret;
        ret = CloneFactory.copy(new PayTrans(), po);
        ret.setRefundTransRepository(this.refundTransRepository);
        ret.setAccountRepository(this.accountRepository);
        ret.setPayAdaptor(this.factory);
        ret.setPayTransRepostory(this);
        return ret;
    }


    /**
     * 由id返回支付交易对象
     * @author Ming Qiu
     * <p>
     * date: 2022-11-06 23:31
     * @param id
     * @return
     * @throws RuntimeException
     * @throws BusinessException 无此对象
     */
    public PayTrans findById(Long shopId, Long id) throws RuntimeException{

        PayTransPo po = this.findPo(id);
        this.validateObj(shopId, po);
        return build(po);
    }

    /**
     * 按照accountIds查询
     * @param accountIds account id list
     * @param transNo 渠道交易号
     * @param status 状态
     * @param beginTime 交易起时间
     * @param endTime 交易止时间
     * @param page 页
     * @param pageSize 每页数目
     * @return
     * @throws RuntimeException
     */
    public PageInfo<PayTrans> retrieveByAccountId(List<Long> accountIds, String transNo, Integer status, LocalDateTime beginTime, LocalDateTime endTime, Integer page, Integer pageSize){

        Specification<PayTransPo> spec = ((root, query, criteriaBuilder) ->{
            List<Predicate> list = new ArrayList<>();
            if (Objects.nonNull(transNo)) {
                list.add(criteriaBuilder.equal(root.get("transNo"), transNo));
            }
            if (Objects.nonNull(status)) {
                list.add(criteriaBuilder.equal(root.get("status"), status.byteValue()));
            }
            if (Objects.nonNull(beginTime)) {
                list.add(criteriaBuilder.greaterThanOrEqualTo(root.get("timeBegin"), beginTime));
            }
            if (Objects.nonNull(endTime)) {
                list.add(criteriaBuilder.lessThanOrEqualTo(root.get("timeExpire"), endTime));
            }
            Predicate[] predicates = list.toArray(new Predicate[0]);
            return  criteriaBuilder.and(predicates);
        });
        Pageable pageable = PageRequest.of(page -1 , pageSize);
        Page<PayTransPo> ret = this.payTransPoMapper.findAll(spec, pageable);
        return transferToPageInfo(ret, (PayTransPo po)-> this.build(po));
    }

    public PageInfo<PayTrans> retrieveByChannelId(Long channelId, String transNo, Integer status, LocalDateTime beginTime, LocalDateTime endTime, Integer page, Integer pageSize) throws RuntimeException{
        Specification<PayTransPo> spec = ((root, query, criteriaBuilder) ->{
            List<Predicate> list = new ArrayList<>();
            if (Objects.nonNull(transNo)) {
                list.add(criteriaBuilder.equal(root.get("transNo"), transNo));
            }
            if (Objects.nonNull(status)) {
                list.add(criteriaBuilder.equal(root.get("status"), status.byteValue()));
            }
            if (Objects.nonNull(beginTime)) {
                list.add(criteriaBuilder.greaterThanOrEqualTo(root.get("timeBegin"), beginTime));
            }
            if (Objects.nonNull(endTime)) {
                list.add(criteriaBuilder.lessThanOrEqualTo(root.get("timeExpire"), endTime));
            }
            Predicate[] predicates = list.toArray(new Predicate[0]);
            return  criteriaBuilder.and(predicates);
        });
        Pageable pageable = PageRequest.of(page -1 , pageSize);
        Page<PayTransPo> ret = this.payTransPoMapper.findAll(spec, pageable);
        return transferToPageInfo(ret, (PayTransPo po)-> this.build(po));
    }

    public Optional<PayTrans> findByOutNo(String outNo){
        Assert.hasText(outNo, "findByOutNo: outNo should not be blank");
        return this.payTransPoMapper.findByOutNo(outNo).map(po -> this.build(po));
    }

    /**
     * 查询支付成功的交易
     * @param endTime successTime在endTime之前的
     * @param accountId 支付渠道
     * @param page 页
     * @param pageSize 每页数目
     * @return
     */
    public PageInfo<PayTrans> retrieveSuccessPayTransBySuccessTimeBefore(Long accountId, Instant endTime, Integer page, Integer pageSize){
        Pageable pageable = PageRequest.of(page -1 , pageSize);
        Page<PayTransPo> ret = this.payTransPoMapper.findByAccountIdAndStatusAndSuccessTimeBefore(accountId,PayTrans.SUCCESS, endTime, pageable);
        return transferToPageInfo(ret, (PayTransPo po)-> this.build(po));
    }


    public void update(PayTrans obj) {
        Assert.notNull(obj, "update: PayTrans obj should not be null");
        Assert.notNull(obj.getId(),"update: PayTrans obj id should not be null");
        PayTransPo oldPo = this.findPo(obj.getId());
        PayTransPo po = CloneFactory.copyNotNull(oldPo, obj);

        UserToken user = UserContext.getLoginUser();
        if (user != null) {
            po.setModifier(user.getName());
        }
        po.setGmtModified(Instant.now());

        this.payTransPoMapper.save(po);
    }

    public PayTrans insert(PayTrans trans) {
        Assert.notNull(trans, "update: PayTrans obj should not be null");
        log.debug("insert: obj = {}", trans);
        PayTransPo po = CloneFactory.copyNotNull(new PayTransPo(), trans);
        log.debug("insert: po = {}", po);
        po.setId(null);
        UserToken user = UserContext.getLoginUser();
        if (user != null) {
            po.setCreator(user.getName());
        }
        po.setGmtCreate(Instant.now());
        // 设置 inRefund 默认值为 0（表示未退款）
        if (po.getInRefund() == null) {
            po.setInRefund((byte) 0);
        }
        // 设置 divAmount 默认值为 0（表示未分账）
        if (po.getDivAmount() == null) {
            po.setDivAmount(0L);
        }
        this.payTransPoMapper.save(po);
        trans.setId(po.getId());
        return trans;
    }

    private PayTransPo findPo(Long id) throws BusinessException{
        return this.payTransPoMapper.findById(id).orElseThrow(()->{
            String[] args = new String[]{"${PayTrans.name}", id.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        });
    }

    private void validateObj(Long shopId, PayTransPo po){
        if (!PLATFORM.equals(shopId) && !shopId.equals(po.getShopId())){
            String[] args = new String[]{"${PayTrans.name}", po.getId().toString(),shopId.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }
}
