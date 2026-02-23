package com.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class SystemApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(SystemApplication.class, args);

        // 打印所有注册的 Bean
        System.out.println("=== 应用启动完成 ===");
        System.out.println("注册的 Controller Beans:");
        String[] beanNames = context.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            if (beanName.toLowerCase().contains("controller")) {
                System.out.println(" - " + beanName);
            }
        }
        System.out.println("===================");
    }
}