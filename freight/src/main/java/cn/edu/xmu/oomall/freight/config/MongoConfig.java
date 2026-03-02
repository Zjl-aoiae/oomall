//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.config;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ReadPreference;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.spi.dns.InetAddressResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;
import java.util.stream.Collectors;


@Configuration
public class MongoConfig extends AbstractMongoClientConfiguration {

    @Value("${replicaset.mongodb.hosts}")
    private String hosts;

    @Value("${replicaset.mongodb.replica-set}")
    private String replicaSet;

    @Value("${replicaset.mongodb.read-preference}")
    private String readPreference;

    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username}")
    private String username;

    @Value("${spring.data.mongodb.password}")
    private String password;

    @Override
    protected String getDatabaseName() {
        return this.database;
    }

    @Override
    public MongoClient mongoClient() {
        // 解析主机列表，同时构建 主机名→IP地址 映射表
        Map<String, String> hostToIpMap = new HashMap<>();
        List<ServerAddress> serverAddresses = Arrays.stream(hosts.split(","))
                .map(host -> {
                    String[] hostPort = host.split(":");
                    String hostName = hostPort[0].trim();
                    int port = Integer.parseInt(hostPort[1].trim());
                    // 如果hosts配置中用的是IP地址，记录下来方便后续DNS解析
                    if (hostName.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {
                        // IP地址，不需要额外映射
                    }
                    return new ServerAddress(hostName, port);
                })
                .collect(Collectors.toList());

        // 构建 hostname→IP 的映射（用于副本集成员发现时，将服务端返回的主机名解析为IP）
        String[] hostArray = hosts.split(",");
        if (hostArray.length >= 3) {
            String[] ips = new String[hostArray.length];
            for (int i = 0; i < hostArray.length; i++) {
                ips[i] = hostArray[i].split(":")[0].trim();
            }
            // 映射 mongo1→第一个IP, mongo2→第二个IP, mongo3→第三个IP
            hostToIpMap.put("mongo1", ips[0]);
            hostToIpMap.put("mongo2", ips[1]);
            hostToIpMap.put("mongo3", ips[2]);
        }

        // 创建认证信息
        MongoCredential credential = MongoCredential.createCredential(username, database, password.toCharArray());

        // 设置读取偏好
        ReadPreference readPref = ReadPreference.valueOf(readPreference.toUpperCase());

        // 自定义DNS解析器：当MongoDB副本集返回mongo1/mongo2/mongo3主机名时，将其解析为对应的IP地址
        InetAddressResolver customResolver = hostString -> {
            String mappedIp = hostToIpMap.get(hostString);
            if (mappedIp != null) {
                return Collections.singletonList(InetAddress.getByName(mappedIp));
            }
            // 回退到默认DNS解析
            return Arrays.asList(InetAddress.getAllByName(hostString));
        };

        // 构建客户端设置
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyToClusterSettings(builder -> builder.hosts(serverAddresses)
                        .requiredReplicaSetName(replicaSet))
                .credential(credential)
                .readPreference(readPref)
                .inetAddressResolver(customResolver)
                .addCommandListener(new MongoCommandLogger())
                .build();

        return MongoClients.create(settings);
    }

    @Bean
    public MongoTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }
}

