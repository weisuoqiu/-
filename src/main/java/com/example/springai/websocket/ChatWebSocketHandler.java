package com.example.springai.websocket;

import com.example.springai.dto.EmailDTO;
import com.example.springai.model.Judge;
import com.example.springai.service.JudgeService;
import com.example.springai.service.SendEmail;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.io.IOException;
import java.util.Date;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.springai.model.ChatRequest;
import com.example.springai.model.History;
import com.example.springai.service.HistoryService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final HistoryService historyService;
    private final wsOpenAiChatModel openAiChatModel;
    private final JudgeService judgeService;
    private final SendEmail sendEmail;

    // 构造方法注入 HistoryService 和 wsOpenAiChatModel
    public ChatWebSocketHandler(HistoryService historyService, wsOpenAiChatModel openAiChatModel,
                                JudgeService judgeService, SendEmail sendEmail) {
        this.historyService = historyService;
        this.openAiChatModel = openAiChatModel;
        this.judgeService = judgeService;
        this.sendEmail = sendEmail;
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {

        String payload = message.getPayload(); // 从客户端接收消息
        ChatRequest request = parseMessage(payload); // 定义一个方法解析 JSON
        String question = request.getText();
        String userId = request.getUserId();
        String username = request.getUsername();
        String parentEmail = request.getParentEmail();

        // 初始化累积响应的 StringBuilder
        StringBuilder responseBuilder = new StringBuilder();

        // 使用 Flux<String> 流式返回数据给客户端
        Flux<String> aiResponse = openAiChatModel.stream(question)
                .doOnNext(chunk -> {
                    if (!"[DONE]".equalsIgnoreCase(chunk)) {
                        responseBuilder.append(chunk); // 累加 AI 响应内容
                    }
                })
                .map(chunk -> "data:" + chunk + "\n\n")
                .concatWith(Mono.just("data:[DONE]\n\n"));

        // 向客户端发送流式消息，同时监听完成事件
        aiResponse.subscribe(response -> {
            try {
                session.sendMessage(new TextMessage(response));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }, error -> {
            // 异常处理
            error.printStackTrace();
        }, () -> {
//             在流式响应结束后保存到数据库
            History history = new History();
            history.setId(UUID.randomUUID().toString().replaceAll("-", ""));
            history.setQuestion(question);
            history.setResult(responseBuilder.toString());
            history.setUserId(userId);
            history.setUsername(username);
            history.setTime(new Date(System.currentTimeMillis()));
            historyService.saveHistory(history);





            String prompt = "现在你的角色是分析师，请分析以下内容，其中question是留守儿童提出的问题，result是大模型陪聊的结果，请判断改留守儿童是否有心理问题，" +
                    "输出的格式为固定的JSON格式，json中为两部分key与result" +
                    "key为0或1，如果为0表示没有心理问题，1表示有心理问题" +
                    "result为大模型判断具体什么问题" +
                    "输出示例：{\"key\":\"0\",\"result\":\"抑郁症\"}";

            String content = prompt + "\nquestion:" + question + "\nresult:" + responseBuilder.toString();

            // 初始化累积响应内容的 StringBuilder
            StringBuilder responseContentBuilder = new StringBuilder();

            // 处理 Flux<String> answer 数据流
            Flux<String> answer = openAiChatModel.stream(content)
                    .doOnNext(chunk -> {
                        if (!"[DONE]".equalsIgnoreCase(chunk)) {
                            responseContentBuilder.append(chunk); // 累加 AI 响应内容
                        }
                    })
                    .map(chunk -> "data:" + chunk + "\n\n")
                    .concatWith(Mono.just("data:[DONE]\n\n"));

            // 监听流完成事件并处理累积的内容
            answer.subscribe(response -> {

            }, error -> {
                // 异常处理
                error.printStackTrace();
            }, () -> {
                // 在流式响应结束后处理累积数据
                String completeResponse = responseContentBuilder.toString();

                // 定义正则表达式，匹配 "key" 字段的值
                Pattern pattern = Pattern.compile("\"key\":\\s*\"(\\d+)\"");
                Matcher matcher = pattern.matcher(completeResponse);

                int value = 0; // 默认值
                if (matcher.find()) {
                    String key = matcher.group(1); // 获取 key 的值
                    value = Integer.parseInt(key); // 转换为 int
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

                // 构造 Judge 对象并保存
                Judge judge = new Judge();
                judge.setId(UUID.randomUUID().toString().replaceAll("-", ""));
                judge.setContent(content);
                judge.setJudge(value);
                judge.setTime(new Date(System.currentTimeMillis()));
                judge.setUserId(userId);
                judge.setAnswer(completeResponse); // 设置完整响应内容
                judge.setUsername(username);
                judgeService.saveJudge(judge);
            });

        });
    }


    private ChatRequest parseMessage(String payload) {
        // 假设 payload 是 JSON 格式，可以使用库解析
        // 例如使用 Jackson ObjectMapper 解析为 ChatRequest 对象
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(payload, ChatRequest.class);
        } catch (Exception e) {
            throw new RuntimeException("Invalid message format: " + payload, e);
        }
    }
}
