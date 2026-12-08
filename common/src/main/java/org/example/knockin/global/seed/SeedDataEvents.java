package org.example.knockin.global.seed;

import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;

public final class SeedDataEvents {
    private SeedDataEvents() {}

    public record AgreementIds(Long termsLogId, Long privacyLogId) {
    }

    public record LifePatternIds(Long bedtimeId, Long cleanlinessId, Long firstChoiceId) {
    }

    public record Metadata(Long seoulId, List<Long> townIds, Files files) {
    }

    public record Files(Long profileId, Long boardId, Long roomTypeId, Long roomOptionId, Long lifePatternId, Long chatId) {
    }

    public record Members(Long adminId, Long firstUserId, Long secondUserId) {
    }

    public record RoomIds(List<Long> roomTypeIds, Long firstOptionId, Long secondOptionId) {
    }

    public record BoardIds(Long firstId, Long secondId) {
    }

    public record LifeDegreeIds(Long memberPatternId, Long preferenceId, Long preferenceWeightId) {
    }

    public record ChatIds(Long requestId, Long roomId, Long scoreId) {
    }

    public record MatchIds(Long requestId, Long calendarId) {
    }

    public record LoadMembers(List<Long> memberIds, List<Long> seekerIds) {
    }

    public static final class CreateAgreements extends SynchronousQueryEvent<Optional<AgreementIds>> {
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateMemberAgreements extends SynchronousQueryEvent<Boolean> {
        private final Members members;
        private final AgreementIds agreements;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadAgreements extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
    }

    public static final class CreateMetadata extends SynchronousQueryEvent<Metadata> {
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateMemberMetadata extends SynchronousQueryEvent<Boolean> {
        private final Members members;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadMemberMetadata extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
        private final Long adminId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadMetadata extends SynchronousQueryEvent<List<Long>> {
        private final int recordCount;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateMembers extends SynchronousQueryEvent<Members> {
        private final Long profileFileId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadMembers extends SynchronousQueryEvent<LoadMembers> {
        private final int recordCount;
        private final Long supportMemberId;
        private final Long profileFileId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateRoomTypes extends SynchronousQueryEvent<RoomIds> {
        private final Files files;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateRoomProfiles extends SynchronousQueryEvent<Boolean> {
        private final Members members;
        private final Long seoulId;
        private final Long roomTypeId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadRoomProfiles extends SynchronousQueryEvent<Boolean> {
        private final LoadMembers members;
        private final List<Long> regionIds;
        private final List<Long> roomTypeIds;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadRoomTypes extends SynchronousQueryEvent<Boolean> {
        private final List<Long> fileIds;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateInquiries extends SynchronousQueryEvent<Long> {
        private final Members members;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadInquiries extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
        private final Long adminId;
        private final Long inquiryCategoryId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadInquiryCategories extends SynchronousQueryEvent<Boolean> {
        private final int recordCount;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateVerifications extends SynchronousQueryEvent<Boolean> {
        private final Members members;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadVerifications extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreatePayments extends SynchronousQueryEvent<Boolean> {
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadPayments extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
    }

    public static final class CreateLifePatterns extends SynchronousQueryEvent<LifePatternIds> {
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateMemberLife extends SynchronousQueryEvent<LifeDegreeIds> {
        private final Members members;
        private final LifePatternIds patterns;
        private final Long fileId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadMemberLife extends SynchronousQueryEvent<List<LifeDegreeIds>> {
        private final List<Long> memberIds;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadLifePatterns extends SynchronousQueryEvent<Boolean> {
        private final List<Long> fileIds;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateBoards extends SynchronousQueryEvent<BoardIds> {
        private final Members members;
        private final RoomIds room;
        private final Long regionId;
        private final Long fileId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadBoards extends SynchronousQueryEvent<List<Long>> {
        private final List<Long> memberIds;
        private final List<Long> regionIds;
        private final RoomIds room;
        private final Long supportMemberId;
        private final Long boardFileId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateDeclarations extends SynchronousQueryEvent<Boolean> {
        private final Members members;
        private final BoardIds boards;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadDeclarations extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
        private final List<Long> boardIds;
        private final Long supportMemberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateChats extends SynchronousQueryEvent<ChatIds> {
        private final Members members;
        private final Long boardId;
        private final Long chatFileId;
        private final LifeDegreeIds degrees;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadChats extends SynchronousQueryEvent<List<ChatIds>> {
        private final List<Long> memberIds;
        private final List<Long> boardIds;
        private final Long supportMemberId;
        private final Long chatFileId;
        private final List<LifeDegreeIds> degrees;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateMatches extends SynchronousQueryEvent<MatchIds> {
        private final Members members;
        private final ChatIds chat;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadMatches extends SynchronousQueryEvent<List<MatchIds>> {
        private final List<Long> memberIds;
        private final Long supportMemberId;
        private final List<ChatIds> chats;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateAlarms extends SynchronousQueryEvent<Boolean> {
        private final Members members;
        private final ChatIds chat;
        private final MatchIds match;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class CreateLoadAlarms extends SynchronousQueryEvent<Boolean> {
        private final List<Long> memberIds;
        private final Long adminId;
        private final List<ChatIds> chats;
        private final List<MatchIds> matches;
    }
}
