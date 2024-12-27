/**
 * @projectName springAi
 * @package com.example.springai.controller
 * @className com.example.springai.controller.JudgeController
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springai.model.History;
import com.example.springai.model.Judge;
import com.example.springai.service.HistoryService;
import com.example.springai.service.JudgeService;

@RestController
@RequestMapping("/judge")
public class JudgeController {

    @Autowired
    private JudgeService judgeService;
    //通过userId获取历史记录
    @GetMapping("/getJudge")
    public IPage<Judge> getJudge(
                               @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                               @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return judgeService.getJudge(pageNum, pageSize);
    }
}