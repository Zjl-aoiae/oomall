//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.ShopDao;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.model.ShopReturnNo;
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
 * 商铺服务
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
    /**
     * 商铺申请商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public IdNameTypeVo createShop(Shop shop) {
        UserToken user = UserContext.getLoginUser();
        List<Shop> shops = this.shopDao.retrieveByCreator(user.getName(), 1, 10);
        if (shops.size() != 0) {
            String[] args = new String[]{user.getId().toString()};
            throw new BusinessException(ShopReturnNo.SHOP_USER_HASSHOP, JacksonUtil.toJson(args));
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
    public ShopVo findShopById(Long id) {
        Shop ret = this.shopDao.findById(id);
        return new ShopVo(ret);
    }

    /**
     * 顾客根据名称查询商铺（只返回status为ONLINE和OFFLINE的商铺）
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public PageInfo<IdNameTypeVo> findShopByName(String name, Integer page, Integer pageSize) {
        List<Byte> validStatus = List.of(Shop.ONLINE, Shop.OFFLINE);
        List<Shop> ret = this.shopDao.findByNameAndStatusIn(name, validStatus, page, pageSize);
        List<IdNameTypeVo> content = ret.stream()
                .map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build())
                .collect(Collectors.toList());
        return PageInfo.<IdNameTypeVo>builder()
                .content(content)
                .number(page)
                .size(pageSize)
                .build();
    }

    /**
     * 商户修改商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void updateShop(Shop shop) {
        Shop oldShop = this.shopDao.findById(shop.getId());
        if (oldShop.getStatus().equals(Shop.ABANDON)) {
            String[] args = new String[]{"${Shop.name}", shop.getId().toString(), oldShop.getStatusName()};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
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
    /**
     * 平台管理人员或商户上线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void onlineShop(Long shopId) {
        Shop shop = this.shopDao.findById(shopId);
        shop.online();
    }

    /**
     * 平台管理人员或商户下线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void offlineShop(Long shopId) {
        Shop shop = this.shopDao.findById(shopId);
        shop.offline();
    }

    /**
     * 平台管理人员审核商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void updateShopAudit(Long shopId, Boolean conclusion) {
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
    public void deleteShop(Long id) {
        Shop shop = this.shopDao.findById(id);
        shop.abandon();
    }

    /**
     * 平台管理人员查询商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public PageInfo<IdNameTypeVo> findAllShops(Byte status, String name, Integer page, Integer pageSize) {
        List<Byte> validStatus;
        if (Objects.isNull(status)) {
            validStatus = List.of(Shop.OFFLINE, Shop.NEW, Shop.ONLINE, Shop.ABANDON);
        } else {
            validStatus = List.of(status);
        }
        List<Shop> shops = this.shopDao.findByNameAndStatusIn(name, validStatus, page, pageSize);
        List<IdNameTypeVo> content = shops.stream()
                .map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build())
                .collect(Collectors.toList());
        return PageInfo.<IdNameTypeVo>builder()
                .content(content)
                .number(page)
                .size(pageSize)
                .build();
    }

}
