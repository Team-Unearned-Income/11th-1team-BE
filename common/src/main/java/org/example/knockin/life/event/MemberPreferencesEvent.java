package org.example.knockin.life.event;

import java.util.List;
import org.example.knockin.life.dto.ModifyPreferencesLifeStyleDto;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public abstract class MemberPreferencesEvent<T> extends SynchronousQueryEvent<T> {
    private final Long memberId;

    private MemberPreferencesEvent(Long memberId) {
        this.memberId = memberId;
    }

    @Getter
    public static final class SaveLifestyle extends MemberPreferencesEvent<List<Long>> {
        private final List<Long> lifestyleIds;

        public SaveLifestyle(Long memberId, List<Long> lifestyleIds) {
            super(memberId);
            this.lifestyleIds = lifestyleIds;
        }
    }

    @Getter
    public static final class SaveLifestyleLog extends MemberPreferencesEvent<List<Long>> {
        private final List<Long> lifestyleIds;

        public SaveLifestyleLog(Long memberId, List<Long> lifestyleIds) {
            super(memberId);
            this.lifestyleIds = lifestyleIds;
        }
    }

    @Getter
    public static final class SaveConditions extends MemberPreferencesEvent<List<Long>> {
        private final List<Long> conditionIds;

        public SaveConditions(Long memberId, List<Long> conditionIds) {
            super(memberId);
            this.conditionIds = conditionIds;
        }
    }

    @Getter
    public static final class SaveConditionsLog extends MemberPreferencesEvent<List<Long>> {
        private final List<Long> conditionIds;

        public SaveConditionsLog(Long memberId, List<Long> conditionIds) {
            super(memberId);
            this.conditionIds = conditionIds;
        }
    }

    @Getter
    public static final class ModifyLifestyle extends MemberPreferencesEvent<Boolean> {
        private final ModifyPreferencesLifeStyleDto.Request request;

        public ModifyLifestyle(Long memberId, ModifyPreferencesLifeStyleDto.Request request) {
            super(memberId);
            this.request = request;
        }
    }

    @Getter
    public static final class ModifyConditions extends MemberPreferencesEvent<Boolean> {
        private final List<Long> conditionIds;

        public ModifyConditions(Long memberId, List<Long> conditionIds) {
            super(memberId);
            this.conditionIds = conditionIds;
        }
    }
}
