package com.project.eventra.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Turns on Spring Data auditing so that @CreatedDate / @LastModifiedDate fields are populated.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
