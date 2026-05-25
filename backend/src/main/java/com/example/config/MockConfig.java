package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;

@Configuration
public class MockConfig {

    @Bean
    public MockGenerator mockGenerator() {
        return new MockGenerator();
    }

    public static class MockGenerator {
        private final Random random = new Random();

        public Object generateMock(Class<?> returnType) {
            if (returnType == String.class) {
                return "mock_string_value";
            } else if (returnType == Integer.class || returnType == int.class) {
                return random.nextInt(1000);
            } else if (returnType == Long.class || returnType == long.class) {
                return random.nextLong();
            } else if (returnType == Boolean.class || returnType == boolean.class) {
                return random.nextBoolean();
            } else if (returnType == Double.class || returnType == double.class) {
                return random.nextDouble() * 100;
            } else {
                try {
                    return returnType.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    return null;
                }
            }
        }
    }

}