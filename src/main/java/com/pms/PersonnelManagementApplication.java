package com.pms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Uygulamanın giriş noktası.
 *
 * <p>{@code @SpringBootApplication} şu üç anotasyonu birleştirir:
 * <ul>
 *   <li>{@code @Configuration}: bu sınıf bean tanımları içerebilir,</li>
 *   <li>{@code @EnableAutoConfiguration}: classpath'teki kütüphanelere göre (JPA, Security, Thymeleaf...)
 *       gerekli bean'ler otomatik oluşturulur,</li>
 *   <li>{@code @ComponentScan}: {@code com.pms} paketi ve alt paketlerindeki
 *       {@code @Component, @Service, @Repository, @Controller} sınıfları taranıp
 *       IoC container'a bean olarak kaydedilir.</li>
 * </ul>
 * Böylece nesneleri biz {@code new} ile oluşturmayız; container oluşturur ve
 * bağımlılıklarını (dependency) enjekte eder.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PersonnelManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(PersonnelManagementApplication.class, args);
    }
}
