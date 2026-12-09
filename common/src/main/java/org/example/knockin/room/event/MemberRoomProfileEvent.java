package org.example.knockin.room.event;

import org.example.knockin.room.dto.ModifyProfileRoomInfoDto;
import org.example.knockin.room.dto.SaveProfileRoomInfoDto;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public abstract class MemberRoomProfileEvent extends SynchronousQueryEvent<Boolean> {
    private final Long memberId;

    private MemberRoomProfileEvent(Long memberId) {
        this.memberId = memberId;
    }

    @Getter
    public static final class Save extends MemberRoomProfileEvent {
        private final SaveProfileRoomInfoDto.Request request;

        public Save(Long memberId, SaveProfileRoomInfoDto.Request request) {
            super(memberId);
            this.request = request;
        }
    }

    @Getter
    public static final class Modify extends MemberRoomProfileEvent {
        private final ModifyProfileRoomInfoDto.Request request;

        public Modify(Long memberId, ModifyProfileRoomInfoDto.Request request) {
            super(memberId);
            this.request = request;
        }
    }

    public static final class Exists extends MemberRoomProfileEvent {
        public Exists(Long memberId) {
            super(memberId);
        }
    }
}
