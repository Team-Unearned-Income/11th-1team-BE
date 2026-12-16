package org.example.knockin.member.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.entity.Gender;

@Getter
public class BoardEligibleMembersQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final Long requesterId;
    private final Gender gender;

    public BoardEligibleMembersQueryEvent(Long requesterId, Gender gender) {
        this.requesterId = requesterId;
        this.gender = gender;
    }
}
