/**
 * @projectName springAi
 * @package com.example.springai.mapper
 * @className com.example.springai.mapper.JudgeMapper
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springai.model.Judge;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface JudgeMapper extends BaseMapper<Judge> {
}
