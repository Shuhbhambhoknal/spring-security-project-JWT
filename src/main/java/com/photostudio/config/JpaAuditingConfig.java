package com.photostudio.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

//JPA Auditing automatically maintains when a record was created and when it was last updated, without writing that logic manually

//Declares a Spring configuration class
//Enables JPA auditing
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
