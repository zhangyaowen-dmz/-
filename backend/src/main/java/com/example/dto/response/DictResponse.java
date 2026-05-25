package com.example.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "数据字典响应")
public class DictResponse {

    @Schema(description = "字典类型", example = "user_status")
    private String dictType;

    @Schema(description = "字典编码", example = "1")
    private String dictCode;

    @Schema(description = "字典名称", example = "启用")
    private String dictName;

    @Schema(description = "字典值", example = "1")
    private String dictValue;

}