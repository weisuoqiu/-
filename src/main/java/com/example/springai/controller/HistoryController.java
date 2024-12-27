/**
 * @projectName springAi
 * @package com.example.springai.controller
 * @className com.example.springai.controller.HistoryController
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springai.model.History;
import com.example.springai.service.HistoryService;

@RestController
@RequestMapping("/history")
public class HistoryController {
    @Autowired
    private HistoryService historyService;
    //通过userId获取历史记录
    @GetMapping("/getHistory")
    public IPage<History> getHistory(@RequestParam(value = "userId") String userId,
                                     @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                                     @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return historyService.getHistory(userId, pageNum, pageSize);
    }



}