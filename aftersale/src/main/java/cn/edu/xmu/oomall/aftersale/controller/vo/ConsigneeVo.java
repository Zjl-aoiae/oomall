//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收货人信息VO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ConsigneeVo {
    private Long regionId;
    private String address;
    private String name;
    private String mobile;
}


