//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.util;

import cn.edu.xmu.javaee.core.model.UserToken;

import java.time.Instant;

/**
 * 生成用于测试与内部调用的 "Token"（实为 UserToken 的 JSON）。
 * Audit 切面将 Authorization 按 UserToken JSON 解析，此处与之保持一致。
 */
public class JwtHelper {

    /**
     * 生成 UserToken JSON 字符串，用作 Authorization 头内容。
     *
     * @param userId        用户 id
     * @param name          用户名称
     * @param departId      部门 id（0 表示平台管理员）
     * @param userLevel     用户级别
     * @param expireSeconds 有效秒数
     * @return UserToken 的 JSON 字符串，可直接放在 Authorization 头
     */
    public String createToken(long userId, String name, long departId, int userLevel, int expireSeconds) {
        UserToken token = UserToken.builder()
                .id(userId)
                .name(name)
                .departId(departId)
                .userLevel(userLevel)
                .expireTime(Instant.now().plusSeconds(expireSeconds))
                .build();
        return JacksonUtil.toJson(token);
    }
}
