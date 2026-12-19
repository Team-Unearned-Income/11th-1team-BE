package org.example.knockin.chat.dto;

import org.example.knockin.chat.event.ChattingScoreQueryEvent;

public record ChattingScoreDto(Long id, Integer score) implements ChattingScoreQueryEvent.Score {}
