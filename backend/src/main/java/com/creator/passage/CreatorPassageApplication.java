package com.creator.passage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

@SpringBootApplication
@MapperScan("com.creator.passage.mapper")
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 604800)
public class CreatorPassageApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreatorPassageApplication.class, args);
    }
}
