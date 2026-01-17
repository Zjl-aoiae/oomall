//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.service.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 店铺信息返回VO
 * 根据新API定义，使用扁平结构
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Shop.class})
@Getter
public class ShopVo {
    @Setter
    private Long id;

    @Setter
    private String name;

    /**
     * 联系人姓名
     */
    @Setter
    private String consignee;

    /**
     * 联系电话
     */
    @Setter
    private String mobile;

    /**
     * 联系地址
     */
    @Setter
    private String address;

    /**
     * 地区id
     */
    @Setter
    private Long regionId;

    /**
     * 免邮门槛
     */
    @Setter
    private Integer freeThreshold;

    @Setter
    private String creator;

    @Setter
    private String modifier;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    public void setGmtCreate(Instant gmtCreate) {
        if (gmtCreate != null) {
            this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    public void setGmtModified(Instant gmtModified) {
        if (gmtModified != null) {
            this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    public ShopVo(Shop shop) {
        super();
        CloneFactory.copy(this, shop);
    }
}
