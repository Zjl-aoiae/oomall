//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 收件人信息 VO
 */
@AllArgsConstructor
@Builder
@Getter
public class ConsigneeVo {
    private String name;
    private String mobile;
    private Long regionId;
    private String address;
}

