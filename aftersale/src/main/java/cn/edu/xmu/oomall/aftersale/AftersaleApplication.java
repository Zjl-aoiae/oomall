//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.aftersale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * @author Generated
 */
@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.oomall.aftersale"})
@EnableJpaRepositories(basePackages = "cn.edu.xmu.oomall.aftersale.mapper")
@EnableFeignClients
@EnableDiscoveryClient
public class AftersaleApplication {

	public static void main(String[] args) {
		SpringApplication.run(AftersaleApplication.class, args);
	}

}


