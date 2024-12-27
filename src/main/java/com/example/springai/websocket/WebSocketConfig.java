/**
 * @projectName springAi
 * @package com.example.springai.config
 * @className com.example.springai.websocket.WebSocketConfig
 * @copyright Copyright 2024 Thunisoft, Inc All rights reserved.
 */
package com.example.springai.websocket;

import com.example.springai.service.JudgeService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.springai.service.HistoryService;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final wsOpenAiChatModel openAiChatModel;
    private final HistoryService historyService;
    private final JudgeService judgeService;

    @Autowired
    public WebSocketConfig(wsOpenAiChatModel openAiChatModel, HistoryService historyService, JudgeService judgeService) {
        this.openAiChatModel = openAiChatModel; // 通过构造器注入
        this.historyService = historyService;  // 通过构造器注入
        this.judgeService = judgeService;

    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new ChatWebSocketHandler(historyService, openAiChatModel, judgeService), "/ws/chat")
                .setAllowedOrigins("*") // 允许所有源
                .addInterceptors(new HttpSessionHandshakeInterceptor());
    }
}
