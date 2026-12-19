package org.example.knockin.chat.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingRoom;
import org.example.knockin.chat.exception.ChattingErrorCode;
import org.example.knockin.chat.repository.ChattingRoomRepository;
import org.example.knockin.chat.repository.row.ChatRoomListRow;
import org.example.knockin.chat.repository.row.ChatRoomSourceRow;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.mate.event.ChatRoommateStatusesQueryEvent;
import org.example.knockin.member.event.ExistingMemberIdsQueryEvent;
import org.example.knockin.member.event.MemberChatProfilesQueryEvent;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChattingRoomServiceImpl {

    private final ChattingRoomRepository chattingRoomRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional(readOnly = true)
    public List<ChatRoomListRow> findListRowsByMemberId(Long memberId) {
        List<ChatRoomSourceRow> rows = chattingRoomRepository.findSourceRowsByMemberId(memberId);
        if (rows.isEmpty()) return List.of();

        List<Long> opponentIds = rows.stream().map(ChatRoomSourceRow::opponentMemberId).distinct().toList();
        List<Long> memberIds = new ArrayList<>(opponentIds);
        memberIds.add(memberId);
        Set<Long> existingIds = new HashSet<>(new ExistingMemberIdsQueryEvent(memberIds).publish(publisher));
        if (!existingIds.contains(memberId)) return List.of();
        Map<Long, ChattingRoomBasicInfoRow> profiles = new MemberChatProfilesQueryEvent(opponentIds).publish(publisher).stream()
                .collect(Collectors.toMap(ChattingRoomBasicInfoRow::memberId, profile -> profile));
        Map<Long, ChatRoommateStatusesQueryEvent.Status> statuses = new ChatRoommateStatusesQueryEvent(rows.stream().map(ChatRoomSourceRow::chatRoomId).toList()).publish(publisher);
        return rows.stream().filter(row -> existingIds.contains(row.opponentMemberId())).map(row -> {
            Long roomId = row.chatRoomId();
            Long opponentId = row.opponentMemberId();
            ChattingRoomBasicInfoRow profile = profiles.get(opponentId);
            ChatRoommateStatusesQueryEvent.Status status = statuses.get(roomId);
            return new ChatRoomListRow(roomId, opponentId, profile == null ? null : profile.name(),
                    profile == null ? null : profile.profileImageUrl(), row.createdAt(),
                    status == null ? null : status.status(), status != null && status.roommate(),
                    row.lastMessage(), row.lastMessageAt());
        }).toList();
    }

    public ChattingRoom findByIdOrThrow(Long chatRoomId) {
        return chattingRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new BusinessException(ChattingErrorCode.ROOM_NOT_FOUND));
    }

    public boolean existsActiveRoomBetweenMembers(Long requesterId, Long requesteeId) {
        return chattingRoomRepository.existsActiveRoomBetweenMembers(requesterId, requesteeId);
    }

    public long countActiveRoomsByMemberId(Long memberId) {
        return chattingRoomRepository.countActiveRoomsByMemberId(memberId);
    }

    public ChattingRoom save(ChattingRequired chattingRequired) {
        ChattingRoom chattingRoom = ChattingRoom.builder()
                .chattingRequired(chattingRequired)
                .build();
        return chattingRoomRepository.save(chattingRoom);
    }
}
