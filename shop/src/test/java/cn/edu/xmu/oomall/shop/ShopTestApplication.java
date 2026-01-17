//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.shop;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@ComponentScan(basePackages = {"cn.edu.xmu.javaee.core",
        "cn.edu.xmu.oomall.shop"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {SpringBootApplication.class}),
        })
@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackages = "cn.edu.xmu.oomall.shop.mapper")
public class ShopTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopTestApplication.class, args);
    }
}
