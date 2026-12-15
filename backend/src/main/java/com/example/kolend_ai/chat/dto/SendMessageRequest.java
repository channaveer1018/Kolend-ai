package com.example.kolend_ai.chat.dto;

public record SendMessageRequest(
		String conversationId, 
		String content) {}