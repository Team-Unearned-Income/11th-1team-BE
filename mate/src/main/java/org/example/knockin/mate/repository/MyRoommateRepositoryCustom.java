package org.example.knockin.mate.repository;

import java.util.List;
import java.util.Optional;
import org.example.knockin.mate.entity.MyRoommate;

public interface MyRoommateRepositoryCustom {
    List<Long> findActiveChatRoomIds(List<Long> chatRoomIds);

    List<Long> findActiveMemberIds(List<Long> memberIds);

    boolean isExistRoomMate(Long memberId);

    Optional<MyRoommate> findWithRequiredByMemberId(Long memberId);
}
