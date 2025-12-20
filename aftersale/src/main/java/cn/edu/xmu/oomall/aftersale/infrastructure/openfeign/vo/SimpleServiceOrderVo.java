//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 简单服务单VO（用于接收服务模块返回的数据）
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SimpleServiceOrderVo {
    private Long id;
    private String serialNo;
    private Byte type;
    private Byte status;
    private String description;
    // 其他需要的字段...
}


