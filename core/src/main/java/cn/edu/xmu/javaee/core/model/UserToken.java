//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 简单用户
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
public class UserToken implements Serializable {

    private Long id;
    /**
     * 用户名
     */
    private String name;
    /**
     * 部门id
     */
    private Long departId;

    /**
     * 过期时间
     */
    private Instant expireTime;

    /**
     * 用户级别
     */
    private Integer userLevel;

}
