package org.example.knockin.global.seed;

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
        var patterns = new SeedDataEvents.CreateLifePatterns().publish(eventPublisher);
        var metadata = new SeedDataEvents.CreateMetadata().publish(eventPublisher);
        var files = metadata.files();
        var room = new SeedDataEvents.CreateRoomTypes(files).publish(eventPublisher);
        var members = new SeedDataEvents.CreateMembers(files.profileId()).publish(eventPublisher);

        new SeedDataEvents.CreateMemberAgreements(members, agreements).publish(eventPublisher);
        var degrees = new SeedDataEvents.CreateMemberLife(members, patterns, files.lifePatternId()).publish(eventPublisher);
        new SeedDataEvents.CreateMemberMetadata(members).publish(eventPublisher);
        new SeedDataEvents.CreateVerifications(members).publish(eventPublisher);
        new SeedDataEvents.CreateRoomProfiles(members, metadata.seoulId(), room.roomTypeIds().getFirst())
                .publish(eventPublisher);
        Long boardRegionId = metadata.townIds().isEmpty() ? metadata.seoulId() : metadata.townIds().getFirst();
        var boards = new SeedDataEvents.CreateBoards(members, room, boardRegionId, files.boardId()).publish(eventPublisher);
        new SeedDataEvents.CreateDeclarations(members, boards).publish(eventPublisher);

        Long inquiryCategoryId = new SeedDataEvents.CreateInquiries(members).publish(eventPublisher);
        var chat = new SeedDataEvents.CreateChats(members, boards.firstId(), files.chatId(), degrees).publish(eventPublisher);
        var match = new SeedDataEvents.CreateMatches(members, chat).publish(eventPublisher);
        new SeedDataEvents.CreateAlarms(members, chat, match).publish(eventPublisher);
        new SeedDataEvents.CreatePayments(members.firstUserId()).publish(eventPublisher);

        if (loadTestRecordsPerEntity > 0) {
            seedLoadTestData(loadTestRecordsPerEntity, metadata, room, members, inquiryCategoryId);
        }
    }

    private void seedLoadTestData(int recordCount, Metadata metadata, RoomIds room, Members baseMembers,
                                  Long inquiryCategoryId) {
        var files = metadata.files();
        Long supportMemberId = baseMembers.secondUserId();
        Long adminId = baseMembers.adminId();
        var members = new SeedDataEvents.CreateLoadMembers(recordCount, supportMemberId, files.profileId())
                .publish(eventPublisher);
        var memberIds = members.memberIds();

        new SeedDataEvents.CreateLoadAgreements(memberIds).publish(eventPublisher);
        var boardIds = new SeedDataEvents.CreateLoadBoards(memberIds, metadata.townIds(), room, supportMemberId, files.boardId())
                .publish(eventPublisher);
        new SeedDataEvents.CreateLoadMemberMetadata(memberIds, adminId).publish(eventPublisher);
        new SeedDataEvents.CreateLoadInquiries(memberIds, adminId, inquiryCategoryId).publish(eventPublisher);
        new SeedDataEvents.CreateLoadPayments(memberIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadDeclarations(memberIds, boardIds, supportMemberId).publish(eventPublisher);
        new SeedDataEvents.CreateLoadVerifications(memberIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadRoomProfiles(members, metadata.townIds(), room.roomTypeIds()).publish(eventPublisher);

        var degrees = new SeedDataEvents.CreateLoadMemberLife(memberIds).publish(eventPublisher);
        var chats = new SeedDataEvents.CreateLoadChats(memberIds, boardIds, supportMemberId, files.chatId(), degrees)
                .publish(eventPublisher);
        var matches = new SeedDataEvents.CreateLoadMatches(memberIds, supportMemberId, chats).publish(eventPublisher);
        new SeedDataEvents.CreateLoadAlarms(memberIds, adminId, chats, matches).publish(eventPublisher);

        var lookupFileIds = new SeedDataEvents.CreateLoadMetadata(recordCount).publish(eventPublisher);
        new SeedDataEvents.CreateLoadRoomTypes(lookupFileIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadLifePatterns(lookupFileIds).publish(eventPublisher);
        new SeedDataEvents.CreateLoadInquiryCategories(recordCount).publish(eventPublisher);
    }
}
