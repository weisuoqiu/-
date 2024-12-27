/**
 * @projectName springAi
 * @package com.example.springai.service.impl
 * @className com.example.springai.service.impl.ModelJudgeServiceImpl
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springai.mapper.JudgeMapper;
import com.example.springai.model.Judge;
import com.example.springai.service.JudgeService;

@Service
public class JudgeServiceImpl implements JudgeService {
    @Autowired
    private JudgeMapper judgeMapper;

    @Override
    public void saveJudge(Judge judge) {
        judgeMapper.insert(judge);
    }

    @Override
    public IPage<Judge> getJudge(int pageNum, int pageSize) {
        QueryWrapper<Judge> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("time");    // 按时间倒序排列（最新的记录在前）

        Page<Judge> page = new Page<>(pageNum, pageSize);
        return judgeMapper.selectPage(page, queryWrapper);
    }
}