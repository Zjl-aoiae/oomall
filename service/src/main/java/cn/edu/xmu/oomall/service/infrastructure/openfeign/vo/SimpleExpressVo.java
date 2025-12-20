//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.infrastructure.openfeign.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 简单物流单VO（用于接收物流模块返回的数据）
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SimpleExpressVo {
    private Long id;
    private String billCode;
}

