package com.example.service;

import com.example.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class IdGeneratorService {

    private final SnowflakeIdGenerator snowflakeIdGenerator;

    public IdGeneratorService(SnowflakeIdGenerator snowflakeIdGenerator) {
        this.snowflakeIdGenerator = snowflakeIdGenerator;
    }

    public long generateId() {
        return snowflakeIdGenerator.nextId();
    }

    public String generateIdAsString() {
        return String.valueOf(snowflakeIdGenerator.nextId());
    }
}