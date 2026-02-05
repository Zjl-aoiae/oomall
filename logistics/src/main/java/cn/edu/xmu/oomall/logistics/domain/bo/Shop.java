package cn.edu.xmu.oomall.logistics.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.po.ShopPo;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@CopyFrom({ShopPo.class})
public class Shop {
    private Long id;
    private String name;
}
