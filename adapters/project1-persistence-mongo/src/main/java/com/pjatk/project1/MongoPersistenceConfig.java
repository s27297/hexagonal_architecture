package com.pjatk.project1;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.pjatk.project1.adapters.persistance")
public class MongoPersistenceConfig { }
