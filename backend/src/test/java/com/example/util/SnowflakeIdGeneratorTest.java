package com.example.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SnowflakeIdGeneratorTest {

    private SnowflakeIdGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new SnowflakeIdGenerator(1, 1);
    }

    @Test
    @DisplayName("生成ID - 非空")
    void testGenerateId_NotNull() {
        Long id = generator.nextId();
        assertThat(id).isNotNull();
    }

    @Test
    @DisplayName("生成ID - 唯一")
    void testGenerateId_Unique() {
        long id1 = generator.nextId();
        long id2 = generator.nextId();
        long id3 = generator.nextId();
        
        assertThat(id1).isNotEqualTo(id2);
        assertThat(id2).isNotEqualTo(id3);
        assertThat(id1).isNotEqualTo(id3);
    }

    @Test
    @DisplayName("生成ID - 连续调用")
    void testGenerateId_MultipleCalls() {
        for (int i = 0; i < 100; i++) {
            Long id = generator.nextId();
            assertThat(id).isNotNull();
            assertThat(id).isGreaterThan(0L);
        }
    }

    @Test
    @DisplayName("生成ID字符串 - 非空")
    void testGenerateIdString_NotNull() {
        String id = generator.nextIdStr();
        assertThat(id).isNotNull();
        assertThat(id).isNotEmpty();
    }

    @Test
    @DisplayName("不同WorkerId生成不同ID")
    void testDifferentWorkerId() {
        SnowflakeIdGenerator generator1 = new SnowflakeIdGenerator(1, 1);
        SnowflakeIdGenerator generator2 = new SnowflakeIdGenerator(2, 1);
        
        long id1 = generator1.nextId();
        long id2 = generator2.nextId();
        
        assertThat(id1).isNotEqualTo(id2);
    }
}