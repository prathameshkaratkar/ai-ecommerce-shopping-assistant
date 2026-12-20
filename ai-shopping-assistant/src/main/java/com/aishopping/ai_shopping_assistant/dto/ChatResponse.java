package com.aishopping.ai_shopping_assistant.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatResponse {

    private String response;

    public ChatResponse(String response) {
        this.response = response;
    }
}
