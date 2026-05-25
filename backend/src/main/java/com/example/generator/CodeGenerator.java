package com.example.generator;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.builder.ConfigBuilder;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.util.ArrayList;
import java.util.List;

public class CodeGenerator {

    private static final String AUTHOR = "Generator";
    private static final String OUTPUT_DIR = System.getProperty("user.dir") + "/backend/src/main/java";
    private static final String XML_OUTPUT_DIR = System.getProperty("user.dir") + "/backend/src/main/resources";
    
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/example_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
    private static final String JDBC_USERNAME = "admin";
    private static final String JDBC_PASSWORD = "admin";
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final String PARENT_PACKAGE = "com.example";
    private static final String MODULE_NAME = "";

    public static void main(String[] args) {
        AutoGenerator generator = new AutoGenerator();
        
        generator.setGlobalConfig(globalConfig());
        generator.setDataSource(dataSourceConfig());
        generator.setPackageInfo(packageConfig());
        generator.setStrategy(strategyConfig());
        generator.setTemplate(templateConfig());
        generator.setCfg(injectionConfig());
        
        generator.setTemplateEngine(new VelocityTemplateEngine());
        generator.execute();
    }

    private static GlobalConfig globalConfig() {
        return new GlobalConfig.Builder()
                .outputDir(OUTPUT_DIR)
                .author(AUTHOR)
                .openDir(false)
                .dateType(DateType.TIME_PACK)
                .commentDate("yyyy-MM-dd")
                .build();
    }

    private static DataSourceConfig dataSourceConfig() {
        return new DataSourceConfig.Builder(JDBC_URL, JDBC_USERNAME, JDBC_PASSWORD)
                .driverClassName(JDBC_DRIVER)
                .build();
    }

    private static PackageConfig packageConfig() {
        return new PackageConfig.Builder()
                .parent(PARENT_PACKAGE)
                .moduleName(MODULE_NAME)
                .entity("entity")
                .service("service")
                .serviceImpl("service.impl")
                .mapper("mapper")
                .xml("mapper")
                .controller("controller")
                .build();
    }

    private static StrategyConfig strategyConfig() {
        return new StrategyConfig.Builder()
                .addInclude("sys_user", "sys_role", "sys_menu")
                .addTablePrefix("sys_")
                .entityBuilder()
                    .naming(NamingStrategy.underline_to_camel)
                    .columnNaming(NamingStrategy.underline_to_camel)
                    .enableLombok()
                    .enableChainModel()
                    .formatFileName("%s")
                .serviceBuilder()
                    .formatServiceFileName("%sService")
                    .formatServiceImplFileName("%sServiceImpl")
                .mapperBuilder()
                    .superClass(BaseMapper.class)
                    .formatMapperFileName("%sMapper")
                    .formatXmlFileName("%sMapper")
                .controllerBuilder()
                    .formatFileName("%sController")
                    .enableRestStyle()
                .build();
    }

    private static TemplateConfig templateConfig() {
        return new TemplateConfig.Builder()
                .entity("templates/entity.java.vm")
                .service("templates/service.java.vm")
                .serviceImpl("templates/serviceImpl.java.vm")
                .mapper("templates/mapper.java.vm")
                .xml("templates/mapper.xml.vm")
                .controller("templates/controller.java.vm")
                .build();
    }

    private static InjectionConfig injectionConfig() {
        return new InjectionConfig.Builder()
                .beforeOutputFile((tableInfo, objectMap) -> {
                    List<TableInfo> tableList = new ArrayList<>();
                    tableList.add(tableInfo);
                    objectMap.put("tableList", tableList);
                })
                .customMap(null)
                .build();
    }
}