package com.example.service;

import com.example.dto.response.DictResponse;

import java.util.List;
import java.util.Map;

public interface DictService {

    List<DictResponse> getDictByType(String dictType);

    Map<String, String> getDictMap(String dictType);

    String getDictName(String dictType, String dictValue);

    List<DictResponse> getAllDictTypes();

}