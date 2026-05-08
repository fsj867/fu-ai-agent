package com.fu.fuaiagent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.ai.autoconfigure.vectorstore.pgvector.PgVectorStoreAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication(exclude = {PgVectorStoreAutoConfiguration.class})
@EnableAspectJAutoProxy(exposeProxy = true) // 开启AOP
@MapperScan("com.fu.fuaiagent.mapper")
public class FuAiAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(FuAiAgentApplication.class, args);
    }

}
