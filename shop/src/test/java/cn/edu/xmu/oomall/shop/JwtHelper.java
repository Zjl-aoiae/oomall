//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.shop;

import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;

import java.time.Instant;

/**
 * JWT辅助类，用于生成测试用的token
 * 实际上是生成UserToken的JSON字符串
 */
public class JwtHelper {

    /**
     * 创建token
     *
     * @param userId   用户id
     * @param userName 用户名
     * @param departId 部门id（商铺id）
     * @param userLevel 用户级别
     * @param expireTime 过期时间（秒）
     * @return token字符串（UserToken的JSON表示）
     */
    public String createToken(Long userId, String userName, Long departId, Integer userLevel, int expireTime) {
        UserToken userToken = UserToken.builder()
                .id(userId)
                .name(userName)
                .departId(departId)
                .userLevel(userLevel)
                .expireTime(Instant.now().plusSeconds(expireTime))
                .build();
        return JacksonUtil.toJson(userToken);
    }
}
