/**
 * @projectName springAi
 * @package com.example.springai.controller
 * @className com.example.springai.controller.ChatController
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.controller;

import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.springai.dto.EmailDTO;
import com.example.springai.service.SendEmail;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.springai.config.uuid;
import com.example.springai.model.History;
import com.example.springai.service.HistoryService;


@RestController
@RequestMapping("/ai")
public class ChatController {

    @Autowired
    private OpenAiChatModel openAiChatModel;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private uuid.UuidGenerator uuidGenerator;

    @Autowired
    private SendEmail sendEmail;
    @RequestMapping("/chat")
    public String chat(@RequestParam(value = "msg") String msg,
                       @RequestParam(value = "userId") String userId,
                       @RequestParam(value = "username") String username,
                       @RequestParam(value = "parentEmail") String parentEmail) {
        String question = msg;
        String result = openAiChatModel.call(question);
        History history = new History();
        history.setId(uuidGenerator.generateUuid32());
        history.setQuestion(question);
        history.setResult(result);
        history.setUserId(userId);
        history.setUsername(username);
        history.setTime(new Date(System.currentTimeMillis()));
        historyService.saveHistory(history);

        return result;
    }
}
