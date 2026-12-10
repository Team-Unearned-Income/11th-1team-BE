package org.example.knockin.chat.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.event.MemberBoardIdsQueryEvent;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingRequiredStatus;
import org.example.knockin.chat.event.ChatDeletionIdsQueryEvent;
import org.example.knockin.chat.repository.ChattingRequiredRepository;
import org.example.knockin.chat.repository.row.ChatRequestListRow;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.RequiredErrorCode;
import org.example.knockin.member.event.ExistingMemberIdsQueryEvent;
import org.example.knockin.member.event.MemberChatProfilesQueryEvent;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChattingRequiredServiceImpl {

    private final ChattingRequiredRepository chattingRequiredRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteForMembers(List<Long> memberIds) {
        if (memberIds.isEmpty()) return;
        List<Long> boardIds = new MemberBoardIdsQueryEvent(memberIds).publish(publisher);
        chattingRequiredRepository.deleteForMembers(memberIds, boardIds);
    }

    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public ChatDeletionIdsQueryEvent.Ids findDeletionIdsForMembers(List<Long> memberIds) {
        List<Long> requestIds = chattingRequiredRepository.findIdsForMembers(memberIds);
        return new ChatDeletionIdsQueryEvent.Ids(requestIds,
                chattingRequiredRepository.findRoomIdsByRequestIds(requestIds),
                chattingRequiredRepository.findScoreIdsByRequestIds(requestIds));
    }

    @Transactional(readOnly = true)
    public List<ChatRequestListRow> findAllPendingByRequesteeId(Long requesteeId) {
        List<ChattingRequired> requests = chattingRequiredRepository.findPendingByRequesteeId(requesteeId);
        if (requests.isEmpty()) return List.of();
        List<Long> requesterIds = requests.stream().map(ChattingRequired::getRequesterId).distinct().toList();
        Set<Long> existingIds = new HashSet<>(new ExistingMemberIdsQueryEvent(requesterIds).publish(publisher));
        Map<Long, ChattingRoomBasicInfoRow> profiles = new MemberChatProfilesQueryEvent(requesterIds).publish(publisher).stream()
                .collect(Collectors.toMap(ChattingRoomBasicInfoRow::memberId, profile -> profile));
        return requests.stream().filter(request -> existingIds.contains(request.getRequesterId())).map(request -> {
            ChattingRoomBasicInfoRow profile = profiles.get(request.getRequesterId());
            return new ChatRequestListRow(request.getId(), request.getStatus(), request.getRequesterId(),
                    profile == null ? null : profile.name(), profile == null ? null : profile.birth(),
                    profile == null ? null : profile.gender(), request.getCreatedAt());
        }).toList();
    }

    public ChattingRequired findByIdOrThrow(Long requestId) {
        return chattingRequiredRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(RequiredErrorCode.CHATTING_NOT_FOUND));
    }

    public Optional<ChattingRequired> findLatest(Long requesterId, Long requesteeId) {
        return chattingRequiredRepository.findLatest(requesterId, requesteeId);
    }

    public ChattingRequired savePending(Long requesterId, Long requesteeId, @Nullable Long roommateBoardId) {
        return save(requesterId, requesteeId, roommateBoardId, ChattingRequiredStatus.PENDING);
    }

    public ChattingRequired saveAccepted(Long requesterId, Long requesteeId, @Nullable Long roommateBoardId) {
        return save(requesterId, requesteeId, roommateBoardId, ChattingRequiredStatus.ACCEPTED);
    }

    private ChattingRequired save(Long requesterId, Long requesteeId, @Nullable Long roommateBoardId, ChattingRequiredStatus status) {
        ChattingRequired chattingRequired = ChattingRequired.builder()
                .requesterId(requesterId)
                .requesteeId(requesteeId)
                .roommateBoardId(roommateBoardId)
                .status(status)
                .build();

        return chattingRequiredRepository.save(chattingRequired);
    }
}
