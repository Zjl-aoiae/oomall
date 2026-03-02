package cn.edu.xmu.oomall.logistics.config;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ReadPreference;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 测试用的 MongoDB 配置，设置极短的连接超时，避免测试长时间等待
 */
@Configuration
@Primary
public class TestMongoConfig extends AbstractMongoClientConfiguration {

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
        List<ServerAddress> serverAddresses = Arrays.stream(hosts.split(","))
                .map(host -> {
                    String[] hostPort = host.split(":");
                    return new ServerAddress(hostPort[0], Integer.parseInt(hostPort[1]));
                })
                .collect(Collectors.toList());

        MongoCredential credential = MongoCredential.createCredential(username, database, password.toCharArray());
        ReadPreference readPref = ReadPreference.valueOf(readPreference.toUpperCase());

        // 设置极短的超时时间（1秒），避免测试长时间等待
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyToClusterSettings(builder -> builder
                        .hosts(serverAddresses)
                        .requiredReplicaSetName(replicaSet)
                        .serverSelectionTimeout(1, TimeUnit.SECONDS))
                .applyToSocketSettings(builder -> builder
                        .connectTimeout(1, TimeUnit.SECONDS)
                        .readTimeout(1, TimeUnit.SECONDS))
                .credential(credential)
                .readPreference(readPref)
                .build();

        return MongoClients.create(settings);
    }
}
