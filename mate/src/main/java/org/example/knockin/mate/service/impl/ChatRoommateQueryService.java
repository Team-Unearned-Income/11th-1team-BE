package org.example.knockin.mate.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.dto.RoommateRequestDto;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.event.CancelPendingRoommateRequestEvent;
import org.example.knockin.mate.event.ChatRoommateStatusesQueryEvent;
import org.example.knockin.mate.event.MemberHasRoommateQueryEvent;
import org.example.knockin.mate.event.RoommateRequestsQueryEvent;
import org.example.knockin.mate.repository.MyRoommateRepository;
import org.example.knockin.mate.repository.RoommateMatchingRequiredRepository;
import org.example.knockin.mate.service.impl.RoommateMatchingRequiredServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ChatRoommateQueryService {
    private final MyRoommateRepository myRoommateRepository;
    private final RoommateMatchingRequiredServiceImpl matchingRequiredService;
    private final RoommateMatchingRequiredRepository matchingRequiredRepository;

    public Boolean hasRoommate(Long memberId) {
        return myRoommateRepository.findWithRequiredByMemberId(memberId).isPresent();
    }

    public List<RoommateRequestDto.RoommateMatchingRequiredInfo> findRequests(Long chatRoomId) {
        return List.copyOf(matchingRequiredService.findRequiredDto(chatRoomId));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Boolean cancelPendingRequest(Long chatRoomId) {
        matchingRequiredService.findLatest(chatRoomId)
                .filter(RoommateMatchingRequired::isPending).ifPresent(RoommateMatchingRequired::cancel);
        return true;
    }

    public Map<Long, ChatRoommateStatusesQueryEvent.Status> findStatuses(List<Long> chatRoomIds) {
        if (chatRoomIds.isEmpty()) {
            return Map.of();
        }
        List<RoommateMatchingRequired> requests = matchingRequiredRepository.findLatestByChatRoomIds(chatRoomIds);
        Set<Long> activeRooms = new HashSet<>(myRoommateRepository.findActiveChatRoomIds(chatRoomIds));
        return requests.stream().collect(Collectors.toMap(RoommateMatchingRequired::getChattingRoomId,
                request -> new ChatRoommateStatusesQueryEvent.Status(request.getStatus(), activeRooms.contains(request.getChattingRoomId()))));
    }
}
