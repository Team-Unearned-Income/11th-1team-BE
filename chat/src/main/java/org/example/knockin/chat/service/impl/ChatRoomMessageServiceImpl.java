package org.example.knockin.chat.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.dto.ChatRoomDetailDto;
import org.example.knockin.chat.dto.MessageType;
import org.example.knockin.chat.entity.ChatRoomMessage;
import org.example.knockin.chat.entity.ChattingRoom;
import org.example.knockin.chat.repository.ChatRoomMessageRepository;
import org.example.knockin.chat.repository.row.ChatMessageRow;
import org.example.knockin.chat.repository.row.ChatRoomUnreadCountRow;
import org.example.knockin.meta.event.FileNamesQueryEvent;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatRoomMessageServiceImpl {

    private final ChatRoomMessageRepository chatRoomMessageRepository;
    private final ApplicationEventPublisher publisher;

    public ChatRoomMessage save(String contents, @Nullable Long memberId, ChattingRoom chattingRoom, MessageType type) {
        ChatRoomMessage chatRoomMessage = ChatRoomMessage.builder()
                .contents(contents)
                .memberId(memberId)
                .chattingRoom(chattingRoom)
                .type(type)
                .build();

        return chatRoomMessageRepository.save(chatRoomMessage);
    }

    @Transactional(readOnly = true)
    public List<ChatRoomDetailDto.ChatMessage> findChatMessageDto(Long chatRoomId) {
        List<ChatMessageRow> rows = chatRoomMessageRepository.findMessageRows(chatRoomId);
        List<Long> fileIds = rows.stream().map(ChatMessageRow::fileId).filter(Objects::nonNull).distinct().toList();
        Map<Long, String> fileNames = fileIds.isEmpty() ? Map.of() : new FileNamesQueryEvent(fileIds).publish(publisher);
        return rows.stream().map(row -> new ChatRoomDetailDto.ChatMessage(row.messageId(), row.memberId(),
                row.contents(), row.createdAt(), row.type(),
                row.fileId() == null ? null : fileNames.get(row.fileId()))).toList();
    }

    public List<ChatRoomUnreadCountRow> findUnreadMessageCounts(Long memberId, List<Long> chatRoomIds) {
        return chatRoomMessageRepository.findUnreadMessageCounts(memberId, chatRoomIds);
    }

    public long markUnreadMessagesAsRead(Long chatRoomId, Long memberId) {
        return chatRoomMessageRepository.markUnreadMessagesAsRead(chatRoomId, memberId);
    }
}
