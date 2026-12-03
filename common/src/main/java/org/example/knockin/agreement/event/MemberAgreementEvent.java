package org.example.knockin.agreement.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public abstract class MemberAgreementEvent extends SynchronousQueryEvent<Boolean> {
    private final Long memberId;

    private MemberAgreementEvent(Long memberId) {
        this.memberId = memberId;
    }

    @Getter
    public static final class Save extends MemberAgreementEvent {
        private final List<Long> agreementIds;

        public Save(Long memberId, List<Long> agreementIds) {
            super(memberId);
            this.agreementIds = agreementIds;
        }
    }

    @Getter
    public static final class Modify extends MemberAgreementEvent {
        private final List<Long> agreementIds;

        public Modify(Long memberId, List<Long> agreementIds) {
            super(memberId);
            this.agreementIds = agreementIds;
        }
    }
}
