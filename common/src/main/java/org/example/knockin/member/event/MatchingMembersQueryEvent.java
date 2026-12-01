package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.List;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;

@Getter
public class MatchingMembersQueryEvent extends SynchronousQueryEvent<List<MatchingBasicInfoRow>> {
    private final List<Long> excludeMemberIds;
    private final int limit;
    private final Long likedByMemberId;
    private final Long requesterId;

    public MatchingMembersQueryEvent(List<Long> excludeMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        this.excludeMemberIds = List.copyOf(excludeMemberIds);
        this.limit = limit;
        this.likedByMemberId = likedByMemberId;
        this.requesterId = requesterId;
    }
}
