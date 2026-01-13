//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop;

import cn.edu.xmu.javaee.core.model.UserToken;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * JWT Helper for testing
 */
public class JwtHelper {

    private static final String SECRET = "oomall-secret-key";

    /**
     * 创建 Token
     *
     * @param userId    用户ID
     * @param userName  用户名
     * @param departId  部门ID（shopId）
     * @param userLevel 用户级别
     * @param expireTime 过期时间（秒）
     * @return token字符串
     */
    public String createToken(Long userId, String userName, Long departId, Integer userLevel, int expireTime) {
        Instant now = Instant.now();
        Instant expireAt = now.plus(expireTime, ChronoUnit.SECONDS);

        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("userName", userName)
                .withClaim("departId", departId)
                .withClaim("userLevel", userLevel)
                .withExpiresAt(Date.from(expireAt))
                .sign(Algorithm.HMAC256(SECRET));
    }

    /**
     * 验证Token并返回UserToken
     *
     * @param token token字符串
     * @return UserToken
     */
    public UserToken verifyToken(String token) {
        var decodedJWT = JWT.require(Algorithm.HMAC256(SECRET))
                .build()
                .verify(token);

        return UserToken.builder()
                .id(decodedJWT.getClaim("userId").asLong())
                .name(decodedJWT.getClaim("userName").asString())
                .departId(decodedJWT.getClaim("departId").asLong())
                .userLevel(decodedJWT.getClaim("userLevel").asInt())
                .expireTime(decodedJWT.getExpiresAtAsInstant())
                .build();
    }
}
