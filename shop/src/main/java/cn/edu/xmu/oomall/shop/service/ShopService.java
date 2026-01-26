package cn.edu.xmu.oomall.shop.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.StatusVo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.ShopDao;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.vo.ConsigneeVo;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class ShopService {

    private final ShopDao shopDao;
    private final RedisUtil redisUtil;

    /**
     * 商铺申请商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public IdNameTypeVo createShop(Shop shop){
        UserToken user = UserContext.getLoginUser();
        List<Shop> shops = this.shopDao.retrieveByCreator(user.getName(), 1, 10);
        if(shops.size()!=0) {
            throw new BusinessException(ReturnNo.SHOP_USER_HASSHOP, String.format(ReturnNo.SHOP_USER_HASSHOP.getMessage(), user.getId()));
        }
        Shop obj = this.shopDao.insert(shop);
        return IdNameTypeVo.builder().id(obj.getId()).name(obj.getName()).build();
    }

    /**
     * 商户获得商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public ShopVo findShopById(Long id){
        Shop ret = this.shopDao.findById(id);
        ShopVo vo = CloneFactory.copy(new ShopVo(), ret);
        vo.setConsignee(ConsigneeVo.builder()
                .consignee(ret.getConsignee())
                .mobile(ret.getMobile())
                .address(ret.getAddress())
                .regionId(ret.getRegionId())
                .build());
        return vo;
    }

    /**
     * 顾客根据名称查询商铺（只返回status为ONLINE和OFFLINE的商铺）
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public List<Shop> findShopByName(String name, Integer page, Integer pageSize) {
        List<Byte> validStatus = List.of(Shop.ONLINE, Shop.OFFLINE);
        List<Shop> ret = this.shopDao.findByNameAndStatusIn(name, validStatus, page, pageSize);
        return ret;
    }

    /**
     * 商户修改商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void updateShop(Shop shop){
        Shop oldShop = this.shopDao.findById(shop.getId());
        if(oldShop.getStatus().equals(Shop.ABANDON)){
            throw new BusinessException(ReturnNo.STATENOTALLOW, String.format(ReturnNo.STATENOTALLOW.getMessage(), "商铺", shop.getId(), shop.getStatusName()));
        }
        String key = this.shopDao.update(shop);
        this.redisUtil.del(key);
    }

    /**
     * 平台管理人员或商户上线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void onlineShop(Long shopId){
        Shop shop = this.shopDao.findById(shopId);
        shop.online();
    }

    /**
     * 平台管理人员或商户下线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void offlineShop(Long shopId){
        Shop shop = this.shopDao.findById(shopId);
        shop.offline();
    }

    /**
     * 平台管理人员审核商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void updateShopAudit(Long shopId, Boolean conclusion){
        if (conclusion) {
            Shop shop = this.shopDao.findById(shopId);
            shop.approved();
        }
    }

    /**
     * 平台管理人员或商户关闭商铺（只有处于下线状态的商铺才能关闭）
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void deleteShop(Long id){
        Shop shop = this.shopDao.findById(id);
        shop.abandon();
    }

    /**
     * 平台管理人员查询商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public List<Shop> findAllShops(Byte status, String name, Integer page, Integer pageSize) {
        List<Byte> validStatus;
        if (Objects.isNull(status)) {
            validStatus = List.of(Shop.OFFLINE, Shop.NEW, Shop.ONLINE, Shop.ABANDON);
        } else {
            validStatus = List.of(status);
        }
        List<Shop> shops = this.shopDao.findByNameAndStatusIn(name, validStatus, page, pageSize);
        return shops;
    }

    /**
     * 获取所有店铺状态
     *
     * @return 状态列表
     */
    public List<StatusVo> retrieveShopStates() {
        return Shop.STATUSNAMES.keySet().stream()
                .map(key -> new StatusVo(key, Shop.STATUSNAMES.get(key)))
                .collect(Collectors.toList());
    }

}
