package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.dto.response.DictResponse;
import com.example.entity.Dict;
import com.example.mapper.DictMapper;
import com.example.service.DictService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DictServiceImpl implements DictService {

    private final DictMapper dictMapper;

    public DictServiceImpl(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    @Override
    public List<DictResponse> getDictByType(String dictType) {
        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Dict::getDictType, dictType)
                   .eq(Dict::getStatus, 1)
                   .orderByAsc(Dict::getSortOrder);
        
        return dictMapper.selectList(queryWrapper).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, String> getDictMap(String dictType) {
        return getDictByType(dictType).stream()
                .collect(Collectors.toMap(
                        DictResponse::getDictValue,
                        DictResponse::getDictName,
                        (k1, k2) -> k1
                ));
    }

    @Override
    public String getDictName(String dictType, String dictValue) {
        Map<String, String> dictMap = getDictMap(dictType);
        return dictMap.getOrDefault(dictValue, dictValue);
    }

    @Override
    public List<DictResponse> getAllDictTypes() {
        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Dict::getDictType)
                   .groupBy(Dict::getDictType);
        
        return dictMapper.selectList(queryWrapper).stream()
                .map(dict -> {
                    DictResponse response = new DictResponse();
                    response.setDictType(dict.getDictType());
                    return response;
                })
                .collect(Collectors.toList());
    }

    private DictResponse convertToResponse(Dict dict) {
        DictResponse response = new DictResponse();
        response.setDictType(dict.getDictType());
        response.setDictCode(dict.getDictCode());
        response.setDictName(dict.getDictName());
        response.setDictValue(dict.getDictValue());
        return response;
    }

}