package org.example.knockin.member.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberIdsByNameQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final String name;

    public MemberIdsByNameQueryEvent(String name) {
        this.name = name;
    }
}
