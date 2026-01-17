//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.dao;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.mapper.ShopPoMapper;
import cn.edu.xmu.oomall.shop.mapper.po.ShopPo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品Repository
 */
@Repository
@Slf4j
@RequiredArgsConstructor
public class ShopDao {

    public static final String KEY = "S%d";

    @Value("${oomall.shop.shop.timeout}")
    private long timeout;

    private final RedisUtil redisUtil;

    private final ShopPoMapper shopPoMapper;

    private final RegionRepository regionRepository;

    private final SnowFlakeIdWorker snowFlakeIdWorker;

    /**
     * 获得bo对象
     * @author Ming Qiu
     * <p>
     * date: 2022-11-20 11:46
     * @param po
     * @param redisKey
     * @return
     */
    private Shop build(ShopPo po, String redisKey){
        Shop ret = CloneFactory.copy(new Shop(), po);
        if (null != redisKey) {
            redisUtil.set(redisKey, ret, timeout);
        }
        this.build(ret);
        return ret;
    }

    /**
     * 把bo中设置dao
     * @author Ming Qiu
     * <p>
     * date: 2022-11-20 11:46
     * @param bo
     */
    private Shop build(Shop bo){
        bo.setShopDao(this);
        bo.setRegionRepository(this.regionRepository);
        return bo;
    }

    /**
    * 按照id获得对象
    *
    * @param id shop id
    * @return Shop
    */
    public Shop findById(Long id){
        if (null == id) {
            throw new IllegalArgumentException("findById: id is null");
        }
        log.debug("findObjById: id = {}",id);
        String key = String.format(KEY, id);
        Shop shop = (Shop) redisUtil.get(key);
        if (!Objects.isNull(shop)) {
            shop = this.build(shop);
        } else {
            Optional<ShopPo> ret = this.shopPoMapper.findById(id);
            if (ret.isPresent()){
                shop = this.build(ret.get(), key);
            }else{
                String[] args = new String[]{"${Shop.name}", id.toString()};
                throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
            }
        }
        return shop;
    }

    /**
     * 按照name和status获取商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public List<Shop> findByNameAndStatusIn(String name, List<Byte> validStatus, Integer page, Integer pageSize) throws RuntimeException {
        List<Shop> ret = new ArrayList<>();
        Pageable pageable = PageRequest.of(page-1, pageSize);
        List<ShopPo> pos =  this.shopPoMapper.findByNameContainingAndStatusIn(name, validStatus, pageable);
        ret = pos.stream().map(po -> CloneFactory.copy(new Shop(),po)).collect(Collectors.toList());
        log.info("bos size:{}", ret.size());
        return ret;
    }


    /**
     * 插入商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public Shop insert(Shop shop) throws RuntimeException{
        UserToken userToken = UserContext.getLoginUser();
        if (Objects.isNull(userToken)){
             throw new BusinessException(ReturnNo.NEED_LOGIN);
        }
        shop.setCreator(userToken.getName());
        shop.setGmtCreate(Instant.now());
        shop.setStatus(Shop.NEW);
        ShopPo po = CloneFactory.copyNotNull(new ShopPo(), shop);
        po.setId(snowFlakeIdWorker.nextId());
        log.debug("insert: po = {}", po);
        this.shopPoMapper.save(po);
        shop.setId(po.getId());
        return shop;
    }

    /**
     * 商铺修改商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public String update(Shop shop) throws RuntimeException{
        UserToken userToken = UserContext.getLoginUser();
        if (Objects.isNull(userToken)){
            throw new BusinessException(ReturnNo.NEED_LOGIN);
        }
        Assert.notNull(shop.getId(),"save: shop id is null");
        ShopPo oldPo = this.findPo(shop.getId());
        ShopPo po = CloneFactory.copyNotNull(oldPo,shop);
        String key = String.format(KEY, shop.getId());

        po.setModifier(userToken.getName());
        po.setGmtModified(Instant.now());
        log.debug("save: po = {}", po);
        this.shopPoMapper.save(po);
        return key;
    }

    /**
     * 按照创建者找到对象
     *
     * @return List<Shop>
     */
    public List<Shop> retrieveByCreator(String creator, Integer page, Integer pageSize) throws RuntimeException{
        List<Shop> ret = new ArrayList<>();
        Pageable pageable = PageRequest.of(page-1, pageSize);
        List<ShopPo> pos =  this.shopPoMapper.findByCreator(creator, pageable);
        ret = pos.stream().map(po -> CloneFactory.copy(new Shop(),po)).collect(Collectors.toList());
        log.info("bos size:{}", ret.size());
        return ret;
    }

    private ShopPo findPo(Long id){
        return this.shopPoMapper.findById(id).orElseThrow(()->{
            String[] args = new String[] {"${Shop.name}", id.toString()};
            return new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        });
    }
}
