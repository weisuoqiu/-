/**
 * @projectName springAi
 * @package com.example.springai.service
 * @className com.example.springai.service.HistoryService
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springai.model.History;

public interface HistoryService {

    void saveHistory(History history);

    IPage<History> getHistory(String userId, int pageNum, int pageSize);
}