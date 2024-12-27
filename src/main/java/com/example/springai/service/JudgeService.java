/**
 * @projectName springAi
 * @package com.example.springai.service
 * @className com.example.springai.service.ModelJudge
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springai.model.Judge;

public interface JudgeService {
    void saveJudge(Judge judge);
    IPage<Judge> getJudge (int pageNum, int pageSize);
}