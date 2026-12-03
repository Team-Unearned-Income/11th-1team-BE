package org.example.knockin.life.event;

import java.util.List;
import org.example.knockin.life.dto.ModifyProfileLifeStyleDto;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public abstract class MemberLifestyleEvent extends SynchronousQueryEvent<Boolean> {
    private final Long memberId;

    private MemberLifestyleEvent(Long memberId) {
        this.memberId = memberId;
    }

    @Getter
    public static final class Save extends MemberLifestyleEvent {
        private final List<Long> lifestyleIds;

        public Save(Long memberId, List<Long> lifestyleIds) {
            super(memberId);
            this.lifestyleIds = lifestyleIds;
        }
    }

    @Getter
    public static final class Modify extends MemberLifestyleEvent {
        private final ModifyProfileLifeStyleDto.Request request;

        public Modify(Long memberId, ModifyProfileLifeStyleDto.Request request) {
            super(memberId);
            this.request = request;
        }
    }

    public static final class Exists extends MemberLifestyleEvent {
        public Exists(Long memberId) {
            super(memberId);
        }
    }
}
