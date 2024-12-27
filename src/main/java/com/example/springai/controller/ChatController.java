/**
 * @projectName springAi
 * @package com.example.springai.controller
 * @className com.example.springai.controller.ChatController
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.controller;

import java.util.Date;
import java.util.concurrent.TimeUnit;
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
import com.example.springai.model.Judge;
import com.example.springai.service.HistoryService;
import com.example.springai.service.JudgeService;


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
    private JudgeService judgeService;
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


        Judge judge = new Judge();
        String prompt = "现在你的角色是分析师，请分析以下内容，其中question是留守儿童提出的问题，result是大模型陪聊的结果，请判断改留守儿童是否有心理问题，" +
                "输出的格式为固定的JSON格式，json中为两部分key与result" +
                "key为0或1，如果为0表示没有心理问题，1表示有心理问题" +
                "result为大模型判断具体什么问题" +
                "输出示例：{\"key\":\"0\",\"result\":\"抑郁症\"}";

        String content = prompt + "\nquestion:" + question + "\nresult:" + result;
        String answer = openAiChatModel.call(content);

        // 定义正则表达式，匹配 "key" 字段的值
        Pattern pattern = Pattern.compile("\"key\":\\s*\"(\\d+)\"");
        Matcher matcher = pattern.matcher(answer);

        int value = 0;
        // 查找匹配的值
        if (matcher.find()) {
            String key = matcher.group(1); // 获取第一个捕获组，即数字值
            value = Integer.parseInt(key); // 转换为 int 类型
            System.out.println("The value of key is: " + value);
        } else {
            System.out.println("Key not found!");
        }

        //如果有心理问题，向家长发邮件
        if(value == 1)
        {
            EmailDTO emailDTO = new EmailDTO();
            emailDTO.setEmail(parentEmail);
            emailDTO.setTitle("心语连桥聊天平台——提醒服务");
            emailDTO.setContent("请用系统管理员登录心语连桥聊天平台，查询心理分析记录");
            try {
                sendEmail.sendMsg(emailDTO);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        judge.setId(uuidGenerator.generateUuid32());
        judge.setContent(content);
        judge.setJudge(value);
        judge.setTime(new Date(System.currentTimeMillis()));
        judge.setUserId(userId);
        judge.setAnswer(answer);
        judge.setUsername(username);
        judgeService.saveJudge(judge);


        return result;
    }
}
