package org.example.knockin.member.event;

import java.util.List;
import java.util.Optional;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.life.dto.MyPreferencesAllDto;
import org.example.knockin.life.dto.MyProfileAllDto;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.example.knockin.meta.dto.AuthResponse;

public final class MemberCompositeQueryEvent {
    private MemberCompositeQueryEvent() {
    }

    @Getter
    public static final class Login extends SynchronousQueryEvent<Optional<AuthResponse>> {
        private final Long memberId;

        public Login(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class Profile extends SynchronousQueryEvent<MyProfileAllDto.Response> {
        private final Long memberId;

        public Profile(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class ProfileInfo extends SynchronousQueryEvent<MyProfileAllDto.Response.UserInfo> {
        private final Long memberId;

        public ProfileInfo(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class Preferences extends SynchronousQueryEvent<MyPreferencesAllDto.Response> {
        private final Long memberId;

        public Preferences(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class MatchingCandidates extends SynchronousQueryEvent<List<MatchingBasicInfoRow>> {
        private final List<Long> excludeMemberIds;
        private final int limit;
        private final Long likedByMemberId;
        private final Long requesterId;

        public MatchingCandidates(List<Long> excludeMemberIds, int limit, Long likedByMemberId, Long requesterId) {
            this.excludeMemberIds = List.copyOf(excludeMemberIds);
            this.limit = limit;
            this.likedByMemberId = likedByMemberId;
            this.requesterId = requesterId;
        }
    }

    @Getter
    public static final class MatchingCandidate extends SynchronousQueryEvent<Optional<MatchingBasicInfoRow>> {
        private final Long memberId;

        public MatchingCandidate(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class ChatProfile extends SynchronousQueryEvent<Optional<ChattingRoomBasicInfoRow>> {
        private final Long memberId;

        public ChatProfile(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class ChatProfiles extends SynchronousQueryEvent<List<ChattingRoomBasicInfoRow>> {
        private final List<Long> memberIds;

        public ChatProfiles(List<Long> memberIds) {
            this.memberIds = List.copyOf(memberIds);
        }
    }
}
