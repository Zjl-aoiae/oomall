package cn.edu.xmu.oomall.payment.controller;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.util.Date;

/**
 * JWT Helper for generating test tokens
 * @author test
 */
public class JwtHelper {

    private static final String SECRET = "oomall-test-secret-key";

    /**
     * 创建测试用的 JWT Token
     * @param userId 用户ID
     * @param userName 用户名
     * @param departId 部门ID
     * @param userLevel 用户级别 (0=平台管理员, 1=商铺管理员, 2=顾客)
     * @param expireTime 过期时间(秒)
     * @return JWT Token 字符串
     */
    public String createToken(Long userId, String userName, Long departId, Integer userLevel, int expireTime) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET);
        Date expireDate = new Date(System.currentTimeMillis() + expireTime * 1000L);
        
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("userName", userName)
                .withClaim("departId", departId)
                .withClaim("userLevel", userLevel)
                .withExpiresAt(expireDate)
                .sign(algorithm);
    }
}

