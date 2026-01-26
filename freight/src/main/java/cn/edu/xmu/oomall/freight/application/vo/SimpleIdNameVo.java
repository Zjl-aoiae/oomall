//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 简单的 ID + Name VO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimpleIdNameVo {
    private Long id;
    private String name;
}
