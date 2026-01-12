package cn.edu.xmu.oomall.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.oomall.shop"})
public class ShopApplication {
        public static void main(String[] args) {
            SpringApplication.run(ShopApplication.class, args);
        }
}
