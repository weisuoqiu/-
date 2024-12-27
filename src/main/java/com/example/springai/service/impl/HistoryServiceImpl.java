/**
 * @projectName springAi
 * @package com.example.springai.service.impl
 * @className com.example.springai.service.impl.HistoryServiceImpl
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springai.mapper.HistoryMapper;
import com.example.springai.model.History;
import com.example.springai.service.HistoryService;

@Service
public class HistoryServiceImpl implements HistoryService {

    @Autowired
    private HistoryMapper historyMapper;
    @Override
    public void saveHistory(History history) {
        historyMapper.insert(history);
    }

    @Override
    public IPage<History> getHistory(String userId, int pageNum, int pageSize) {
        QueryWrapper<History> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);  // 过滤指定用户 ID
        queryWrapper.orderByDesc("time");    // 按时间倒序排列（最新的记录在前）

        Page<History> page = new Page<>(pageNum, pageSize);
        return historyMapper.selectPage(page, queryWrapper);
    }
}