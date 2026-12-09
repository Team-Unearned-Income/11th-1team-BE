package org.example.knockin.member.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public abstract class MemberHardDeleteCleanupEvent extends SynchronousQueryEvent<Boolean> {
    private final List<Long> memberIds;

    private MemberHardDeleteCleanupEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }

    public final void complete() {
        complete(true);
    }

    @Getter
    public static final class Alarms extends MemberHardDeleteCleanupEvent {
        private final List<Long> chatRequestIds;
        private final List<Long> matchingRequestIds;
        private final List<Long> calendarIds;

        public Alarms(List<Long> memberIds, List<Long> chatRequestIds, List<Long> matchingRequestIds, List<Long> calendarIds) {
            super(memberIds);
            this.chatRequestIds = List.copyOf(chatRequestIds);
            this.matchingRequestIds = List.copyOf(matchingRequestIds);
            this.calendarIds = List.copyOf(calendarIds);
        }
    }

    @Getter
    public static final class Roommates extends MemberHardDeleteCleanupEvent {
        private final List<Long> chatRoomIds;
        private final List<Long> chatScoreIds;

        public Roommates(List<Long> memberIds, List<Long> chatRoomIds, List<Long> chatScoreIds) {
            super(memberIds);
            this.chatRoomIds = List.copyOf(chatRoomIds);
            this.chatScoreIds = List.copyOf(chatScoreIds);
        }
    }

    public static final class Chats extends MemberHardDeleteCleanupEvent {
        public Chats(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class Boards extends MemberHardDeleteCleanupEvent {
        public Boards(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class Declarations extends MemberHardDeleteCleanupEvent {
        public Declarations(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class Inquiries extends MemberHardDeleteCleanupEvent {
        public Inquiries(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class Authentications extends MemberHardDeleteCleanupEvent {
        public Authentications(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class Agreements extends MemberHardDeleteCleanupEvent {
        public Agreements(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class LifePatterns extends MemberHardDeleteCleanupEvent {
        public LifePatterns(List<Long> memberIds) {
            super(memberIds);
        }
    }

    public static final class RoomProfiles extends MemberHardDeleteCleanupEvent {
        public RoomProfiles(List<Long> memberIds) {
            super(memberIds);
        }
    }
}
