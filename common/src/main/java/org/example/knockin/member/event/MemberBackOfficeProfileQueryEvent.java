package org.example.knockin.member.event;

import java.util.List;
import java.util.Optional;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.springframework.data.domain.Pageable;

public final class MemberBackOfficeProfileQueryEvent {
    private MemberBackOfficeProfileQueryEvent() {}

    @Getter
    public static final class ListRows extends SynchronousQueryEvent<List<BoMemberListDto.Response.MemberInfo>> {
        private final Pageable pageable;
        private final BoMemberListDto.Request request;
        private final List<Long> memberIds;

        public ListRows(Pageable pageable, BoMemberListDto.Request request, List<Long> memberIds) {
            this.pageable = pageable;
            this.request = request;
            this.memberIds = memberIds == null ? null : List.copyOf(memberIds);
        }
    }

    @Getter
    public static final class Detail extends SynchronousQueryEvent<Optional<BoMemberDetailDto.Response>> {
        private final Long memberId;

        public Detail(Long memberId) {
            this.memberId = memberId;
        }
    }
}
