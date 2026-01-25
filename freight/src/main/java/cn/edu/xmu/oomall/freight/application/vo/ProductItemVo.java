//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.freight.domain.bo.ProductItem;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@CopyFrom({ProductItem.class})
@Data
public class ProductItemVo {

    private Long orderItemId;

    private Long productId;

    private Integer quantity;

    private Integer weight;
}

