package org.example.knockin.global.seed;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.InitializeSeedDataEvent;
import org.example.knockin.global.seed.SeedDataEvents.AgreementIds;
import org.example.knockin.global.seed.SeedDataEvents.Members;
import org.example.knockin.global.seed.SeedDataEvents.Metadata;
import org.example.knockin.global.seed.SeedDataEvents.RoomIds;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class SeedDataInitializer {
    private final ApplicationEventPublisher eventPublisher;

    @Value("${seed.load-test.records-per-entity:0}")
    private int loadTestRecordsPerEntity;

    @EventListener
    @Transactional
    public void initialize(InitializeSeedDataEvent event) {
        new SeedDataEvents.CreateAgreements().publish(eventPublisher).ifPresent(this::seedData);
        event.complete(true);
    }

    private void seedData(AgreementIds agreements) {
        SeedDataEvents.LifePatternIds patterns = new SeedDataEvents.CreateLifePatterns().publish(eventPublisher);
        Metadata metadata = new SeedDataEvents.CreateMetadata().publish(eventPublisher);
        SeedDataEvents.Files files = metadata.files();
        RoomIds room = new SeedDataEvents.CreateRoomTypes(files).publish(eventPublisher);
        Members members = new SeedDataEvents.CreateMembers(files.profileId()).publish(eventPublisher);

        new SeedDataEvents.CreateMemberAgreements(members, agreements).publish(eventPublisher);
        SeedDataEvents.LifeDegreeIds degrees = new SeedDataEvents.CreateMemberLife(members, patterns, files.lifePatternId()).publish(eventPublisher);
        new SeedDataEvents.CreateMemberMetadata(members).publish(eventPublisher);
        new SeedDataEvents.CreateVerifications(members).publish(eventPublisher);
        new SeedDataEvents.CreateRoomProfiles(members, metadata.seoulId(), room.roomTypeIds().getFirst())
                .publish(eventPublisher);
        Long boardRegionId = metadata.townIds().isEmpty() ? metadata.seoulId() : metadata.townIds().getFirst();
        SeedDataEvents.BoardIds boards = new SeedDataEvents.CreateBoards(members, room, boardRegionId, files.boardId()).publish(eventPublisher);
        new SeedDataEvents.CreateDeclarations(members, boards).publish(eventPublisher);

        Long inquiryCategoryId = new SeedDataEvents.CreateInquiries(members).publish(eventPublisher);
        SeedDataEvents.ChatIds chat = new SeedDataEvents.CreateChats(members, boards.firstId(), files.chatId(), degrees).publish(eventPublisher);
        SeedDataEvents.MatchIds match = new SeedDataEvents.CreateMatches(members, chat).publish(eventPublisher);
        new SeedDataEvents.CreateAlarms(members, chat, match).publish(eventPublisher);
        new SeedDataEvents.CreatePayments(members.firstUserId()).publish(eventPublisher);

        if (loadTestRecordsPerEntity > 0) {
            seedLoadTestData(loadTestRecordsPerEntity, metadata, room, members, inquiryCategoryId);
        }
    }

    private void seedLoadTestData(int recordCount, Metadata metadata, RoomIds room, Members baseMembers,
                                  Long inquiryCategoryId) {
        SeedDataEvents.Files files = metadata.files();
        Long supportMemberId = baseMembers.secondUserId();
        Long adminId = baseMembers.adminId();
        SeedDataEvents.LoadMembers members = new SeedDataEvents.CreateLoadMembers(recordCount, supportMemberId, files.profileId())
                .publish(eventPublisher);
        List<Long> memberIds = members.memberIds();

        new SeedDataEvents.CreateLoadAgreements(memberIds).publish(eventPublisher);
        List<Long> boardIds = new SeedDataEvents.CreateLoadBoards(memberIds, metadata.townIds(), room, supportMemberId, files.boardId())
                .publish(eventPublisher);
        new SeedDataEvents.CreateLoadMemberMetadata(memberIds, adminId).publish(eventPublisher);
        new SeedDataEvents.CreateLoadInquiries(memberIds, adminId, inquiryCategoryId).publish(eventPublisher);
        new SeedDataEvents.CreateLoadPayments(memberIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadDeclarations(memberIds, boardIds, supportMemberId).publish(eventPublisher);
        new SeedDataEvents.CreateLoadVerifications(memberIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadRoomProfiles(members, metadata.townIds(), room.roomTypeIds()).publish(eventPublisher);

        List<SeedDataEvents.LifeDegreeIds> degrees = new SeedDataEvents.CreateLoadMemberLife(memberIds).publish(eventPublisher);
        List<SeedDataEvents.ChatIds> chats = new SeedDataEvents.CreateLoadChats(memberIds, boardIds, supportMemberId, files.chatId(), degrees)
                .publish(eventPublisher);
        List<SeedDataEvents.MatchIds> matches = new SeedDataEvents.CreateLoadMatches(memberIds, supportMemberId, chats).publish(eventPublisher);
        new SeedDataEvents.CreateLoadAlarms(memberIds, adminId, chats, matches).publish(eventPublisher);

        List<Long> lookupFileIds = new SeedDataEvents.CreateLoadMetadata(recordCount).publish(eventPublisher);
        new SeedDataEvents.CreateLoadRoomTypes(lookupFileIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadLifePatterns(lookupFileIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadInquiryCategories(recordCount).publish(eventPublisher);
    }
}
