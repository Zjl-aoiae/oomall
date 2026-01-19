//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.shop.dao.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.controller.dto.ShopConsigneeDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopModifyDto;
import cn.edu.xmu.oomall.shop.dao.RegionRepository;
import cn.edu.xmu.oomall.shop.dao.ShopDao;
import cn.edu.xmu.oomall.shop.mapper.po.ShopPo;
import com.alibaba.nacos.shaded.com.google.protobuf.FieldType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 商铺对象
 */
@ToString(callSuper = true, doNotUseGetters = true)
@NoArgsConstructor
@CopyFrom({ShopConsigneeDto.class, ShopPo.class,ShopDto.class,ShopModifyDto.class})
@CopyNotNullTo(ShopPo.class)
public class Shop implements Serializable {

    /**
     * 申请
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte NEW = 0;
    /**
     * 下线
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte OFFLINE = 1;
    /**
     * 上线
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte ONLINE = 2;
    /**
     * 停用
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte ABANDON = 3;

    /**
     * 状态和名称的对应
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> STATUSNAMES = new HashMap() {
        {
            put(NEW, "Obj.NEW");
            put(OFFLINE, "Obj.OFFLINE");
            put(ONLINE, "Obj.ONLINE");
            put(ABANDON, "Obj.ABANDON");
        }
    };

    /**
     * 允许的状态迁移
     */
    @JsonIgnore
    @ToString.Exclude
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<>() {
        {
            put(NEW, new HashSet<>() {
                {
                    add(OFFLINE);
                }
            });
            put(OFFLINE, new HashSet<>() {
                {
                    add(ONLINE);
                    add(ABANDON);
                }
            });
            put(ONLINE, new HashSet<>() {
                {
                    add(OFFLINE);
                }
            });
        }
    };


    /**
     * 是否允许状态迁移
     *
     * @param status
     * @return
     * @author Ming Qiu
     * <p>
     * date: 2022-11-13 0:25
     */
    public boolean allowStatus(Byte status) {
        boolean ret = false;

        if (null != status && null != this.status) {
            Set<Byte> allowStatusSet = toStatus.get(this.status);
            if (null != allowStatusSet) {
                ret = allowStatusSet.contains(status);
            }
        }
        return ret;
    }

    /**
     * 获得当前状态名称
     *
     * @return
     * @author Ming Qiu
     * <p>
     * date: 2022-11-13 0:43
     */
    @JsonIgnore
    public String getStatusName() {
        return STATUSNAMES.get(this.status);
    }

    @Setter
    @Getter
    private Long id;

    /**
     * 创建者
     */
    @Setter
    @Getter
    private String creator;

    /**
     * 修改者
     */
    @Setter
    @Getter
    private String modifier;

    /**
     * 创建时间
     */
    @Setter
    @Getter
    private Instant gmtCreate;

    /**
     * 修改时间
     */
    @Setter
    @Getter
    private Instant gmtModified;


    /**
     * 商铺名称
     */
    @Setter
    @Getter
    private String name;

    /**
     * 商铺保证金
     */
    @Setter
    @Getter
    private Long deposit;

    /**
     * 商铺保证金门槛
     */
    @Setter
    @Getter
    private Long depositThreshold;

    /**
     * 状态
     */
    @Setter
    @Getter
    private Byte status;

    /**
     * 详细地址
     */
    @Setter
    @Getter
    private String address;

    /**
     * 联系人
     */
    @Setter
    @Getter
    private String consignee;

    /**
     * 电话
     */
    @Setter
    @Getter
    private String mobile;

    /**
     * 免邮门槛
     */
    @Setter
    @Getter
    private Integer freeThreshold;

    /**
     * 地区
     */
    @Setter
    @Getter
    private Long regionId;


    @ToString.Exclude
    @JsonIgnore
    private Region region;

    @Setter
    @JsonIgnore
    @ToString.Exclude
    private RegionRepository regionRepository;

    public Region getRegion() {
        if (this.region.equals(null) && !this.regionRepository.equals(null)) {
            this.region = this.regionRepository.findById(this.regionId);
        }
        return this.region;
    }

    /**
     * 商铺id
     */


    @ToString.Exclude
    @JsonIgnore
    @Setter
    private ShopDao shopDao;


    /**
     * 商铺审核通过
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void approved() {
        UserToken user= UserContext.getLoginUser();
        if (!this.status.equals(Shop.NEW)) {
            String[] args = new String[] {"${Shop.name}", this.getId().toString(),user.getDepartId().toString()};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }
        this.changeStatus(Shop.OFFLINE);
    }

    /**
     * 关闭商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void abandon() {
        UserToken user= UserContext.getLoginUser();
        if (!this.status.equals(Shop.OFFLINE)){
            String[] args = new String[] {"${Shop.name}", this.getId().toString(),user.getDepartId().toString()};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }
        this.changeStatus(Shop.ABANDON);
    }

    /**
     * 上线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void online() {
        UserToken user= UserContext.getLoginUser();
        if (!this.status.equals(Shop.OFFLINE)) {
            String[] args = new String[] {"${Shop.name}", this.getId().toString(),user.getDepartId().toString()};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }
        this.changeStatus(Shop.ONLINE);
    }

    /**
     * 下线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    public void offline() {
        UserToken user= UserContext.getLoginUser();
        if (!this.status.equals(Shop.ONLINE)) {
            String[] args = new String[] {"${Shop.name}", this.getId().toString(),user.getDepartId().toString()};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }
        this.changeStatus(Shop.OFFLINE);
    }

    /**
     * 修改商铺状态
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    private void changeStatus(Byte status) {
        UserToken user= UserContext.getLoginUser();
        if (!this.allowStatus(status)) {
            // 状态不允许变动
            String[] args = new String[] {"${Shop.name}", this.getId().toString(),user.getDepartId().toString()};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }
        Shop shop = new Shop();
        shop.setStatus(status);
        shop.setId(this.id);
        this.shopDao.update(shop);
    }
}
