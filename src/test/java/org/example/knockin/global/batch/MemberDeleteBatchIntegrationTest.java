package org.example.knockin.global.batch;

import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.chat.entity.ChatRoomMember;
import org.example.knockin.chat.entity.ChatRoomMessage;
import org.example.knockin.chat.entity.ChatRoomFile;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingRequiredStatus;
import org.example.knockin.chat.entity.ChattingRoom;
import org.example.knockin.chat.dto.MessageType;
import org.example.knockin.alarm.entity.AlarmSetting;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.alarm.entity.Notification;
import org.example.knockin.alarm.entity.NotificationAlarm;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;
import org.example.knockin.agreement.entity.AgreementLog;
import org.example.knockin.agreement.entity.MemberAgreement;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.entity.RoommateBoardInterest;
import org.example.knockin.board.entity.RoommateBoardFile;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.meta.entity.File;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.declaration.entity.MemberDeclaration;
import org.example.knockin.declaration.entity.RoommateBoardDeclaration;
import org.example.knockin.inquiry.entity.Inquiry;
import org.example.knockin.inquiry.entity.InquiryCategory;
import org.example.knockin.inquiry.entity.InquiryComment;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.life.entity.MemberLifePattern;
import org.example.knockin.life.entity.MemberLifePatternLog;
import org.example.knockin.life.entity.MemberLifePatternLogDegree;
import org.example.knockin.life.entity.PreferenceCondition;
import org.example.knockin.life.entity.PreferenceConditionLog;
import org.example.knockin.life.entity.PreferenceConditionLogDegree;
import org.example.knockin.life.entity.PreferenceConditionWeight;
import org.example.knockin.life.entity.PreferenceConditionWeightLog;
import org.example.knockin.life.entity.PreferenceConditionWeightLogDegree;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.event.MemberHardDeleteChunkEvent;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.verification.entity.ApproveType;
import org.example.knockin.verification.entity.Authentication;
import org.example.knockin.verification.entity.AuthenticationApprove;
import org.example.knockin.verification.entity.AuthenticationType;
import org.example.knockin.verification.entity.LoginProviderType;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.example.knockin.mate.event.RoommateDeletionIdsQueryEvent;
import org.example.knockin.alarm.service.impl.AlarmServiceImpl;
import org.example.knockin.alarm.entity.RoommateMatchingRequiredAlarm;
import org.example.knockin.alarm.entity.RoommateCalendarAlarm;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarMember;
import org.example.knockin.mate.entity.RoommateHouseRule;
import org.example.knockin.mate.service.impl.RoommateMatchingRequiredServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@IsolatedExternalServices
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:member-delete-batch;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "batch.member-delete.chunk-size=2", "batch.member-delete.cron=-",
        "spring.batch.job.enabled=false", "seed.load-test.records-per-entity=30",
        "logging.level.org.hibernate.SQL=WARN"
})
@ActiveProfiles("test")
class MemberDeleteBatchIntegrationTest {
    private static final List<String> EXTERNAL_REFERENCE_TABLES = List.of(
            "room_profile", "room_offer_profile", "room_seeker_profile",
            "offer_room_type", "seeker_room_type", "room_seeker_profile_region",
            "roommate_board", "roommate_board_interest", "roommate_board_file", "roommate_board_option",
            "member_declaration", "roommate_board_declaration", "inquiry", "inquiry_comment",
            "authentication", "authentication_approve", "member_agreement", "member_life_pattern",
            "member_life_pattern_log", "preference_condition", "preference_condition_log",
            "preference_condition_weight", "preference_condition_weight_log",
            "alarm", "alarm_setting", "notification_alarm", "chatting_required_alarm",
            "roommate_matching_required_alarm", "roommate_calendar_alarm",
            "roommate_matching_required", "roommate_score", "my_roommate",
            "roommate_calendar", "roommate_calendar_member", "roommate_house_rule",
            "chatting_required", "chatting_room", "chatting_score", "chat_room_member", "chat_room_message", "chat_room_file");

    @Autowired JobOperator jobOperator;
    @Autowired Job memberDeleteJob;
    @Autowired JdbcTemplate jdbc;
    @Autowired MemberRepository members;
    @Autowired MemberServiceImpl memberService;
    @Autowired PlatformTransactionManager transactionManager;
    @Autowired EntityManager entityManager;
    @Autowired ApplicationEventPublisher eventPublisher;
    @Autowired AlarmServiceImpl alarmService;
    @Autowired RoommateMatchingRequiredServiceImpl roommateMatchingRequiredService;

    @BeforeEach
    void resetEligibility() {
        jdbc.update("UPDATE member SET is_delete = false, deleted_at = NULL");
    }

    @Test
    void deletesSeededMembersAcrossChunks() throws Exception {
        long members = jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class);
        assertThat(members).isGreaterThan(2);
        LocalDateTime cutoff = LocalDateTime.of(2026, 10, 14, 3, 0);
        // Delete one seeded member first, preserving other members and their shared relationships.
        Long oneMember = jdbc.queryForObject("SELECT id FROM member WHERE provider_id = 'user2_provider_789'", Long.class);
        jdbc.update("UPDATE member SET is_delete = true, deleted_at = ? WHERE id = ?", cutoff.minusDays(1), oneMember);
        List<Long> survivingRecipientsAlarmIds = jdbc.queryForList("""
                SELECT a.id FROM alarm a
                JOIN chatting_required_alarm ca ON ca.id = a.id
                JOIN chatting_required r ON r.id = ca.chatting_required_id
                WHERE a.member_id <> ? AND (r.requester = ? OR r.requestee = ?)
                """, Long.class, oneMember, oneMember, oneMember);
        assertThat(survivingRecipientsAlarmIds).isNotEmpty();
        long alarmsBefore = jdbc.queryForObject("SELECT COUNT(*) FROM alarm", Long.class);
        Map<String, Long> referencesBefore = externalReferenceCounts();
        jdbc.execute("CREATE TABLE seeded_delete_blocker (member_id BIGINT REFERENCES member(id))");
        jdbc.update("INSERT INTO seeded_delete_blocker(member_id) VALUES (?)", oneMember);
        var partial = jobOperator.start(memberDeleteJob, new JobParametersBuilder()
                .addString("cutoff", cutoff.minusMinutes(1).toString()).addLong("chunkSize", 2L).toJobParameters());
        try {
            assertThat(partial.getStatus()).isEqualTo(BatchStatus.FAILED);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM alarm", Long.class)).isEqualTo(alarmsBefore);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class)).isEqualTo(members);
            assertThat(externalReferenceCounts()).isEqualTo(referencesBefore);
        } finally {
            jdbc.execute("DROP TABLE seeded_delete_blocker");
        }
        partial = jobOperator.restart(partial);
        assertThat(partial.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class)).isEqualTo(members - 1);
        survivingRecipientsAlarmIds.forEach(id ->
                assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM alarm WHERE id = ?", Long.class, id)).isZero());
        assertNoOrphanedExternalReferences();
        for (String[] subtype : new String[][]{{"CHATTING_REQUIRED", "chatting_required_alarm"},
                {"ROOM_MATCHING", "roommate_matching_required_alarm"}, {"ROOMMATE_CALENDAR", "roommate_calendar_alarm"}}) {
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM alarm a WHERE a.type = ? AND NOT EXISTS "
                    + "(SELECT 1 FROM " + subtype[1] + " child WHERE child.id = a.id)", Long.class, subtype[0]))
                    .as("JOINED alarm parent must not remain without %s", subtype[1]).isZero();
        }
        jdbc.update("UPDATE member SET is_delete = true, deleted_at = ?", cutoff.minusDays(1));

        var execution = jobOperator.start(memberDeleteJob,
                new JobParametersBuilder().addString("cutoff", cutoff.toString()).addLong("chunkSize", 2L).toJobParameters());

        assertThat(execution.getStatus()).withFailMessage("%s", execution.getAllFailureExceptions())
                .isEqualTo(BatchStatus.COMPLETED);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM roommate_board", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM basic_information", Long.class)).isZero();
        externalReferenceCounts().forEach((table, count) ->
                assertThat(count).as("%s must be empty after deleting all members", table).isZero());
        var step = execution.getStepExecutions().iterator().next();
        assertThat(step.getReadCount()).isEqualTo(members - 1);
        assertThat(step.getCommitCount()).isGreaterThan(1);
    }
    @Test
    void failedChunkRollsBackAndRestartsAfterLastCommittedId() throws Exception {
        LocalDateTime cutoff = LocalDateTime.of(2026, 10, 14, 3, 1);
        List<Long> ids = IntStream.range(0, 5)
                .mapToObj(i -> member(true, cutoff.minusDays(1))).toList();
        Long survivor = member(false, null);
        List<List<RelatedRow>> references = ids.stream()
                .map(id -> externalReferences(id, survivor)).toList();
        jdbc.execute("CREATE TABLE batch_delete_blocker (member_id BIGINT REFERENCES member(id))");
        jdbc.update("INSERT INTO batch_delete_blocker(member_id) VALUES (?)", ids.get(3));
        try {
            var parameters = new JobParametersBuilder().addString("cutoff", cutoff.toString())
                    .addLong("chunkSize", 2L).toJobParameters();
            var failed = jobOperator.start(memberDeleteJob, parameters);
            assertThat(failed.getStatus()).isEqualTo(BatchStatus.FAILED);
            assertThat(members.findAllById(ids)).extracting(Member::getId).containsExactlyInAnyOrderElementsOf(ids.subList(2, 5));
            assertThat(failed.getStepExecutions().iterator().next().getRollbackCount()).isPositive();
            for (int i = 0; i < references.size(); i++) {
                assertRelatedRows(references.get(i), i >= 2);
            }

            jdbc.update("DELETE FROM batch_delete_blocker");
            var restarted = jobOperator.restart(failed);
            assertThat(restarted.getStatus()).withFailMessage("%s", restarted.getAllFailureExceptions())
                    .isEqualTo(BatchStatus.COMPLETED);
            assertThat(restarted.getJobInstance().getInstanceId()).isEqualTo(failed.getJobInstance().getInstanceId());
            assertThat(restarted.getStepExecutions().iterator().next().getReadCount()).isEqualTo(3);
            assertThat(members.findAllById(ids)).isEmpty();
            references.forEach(rows -> assertRelatedRows(rows, false));
            assertThat(members.findById(survivor)).isPresent();
            assertNoOrphanedExternalReferences();
        } finally {
            jdbc.execute("DROP TABLE batch_delete_blocker");
        }
    }

    @Test
    void excludesActiveRecentBoundaryAndMissingDeletionDates() throws Exception {
        LocalDateTime cutoff = LocalDateTime.of(2026, 10, 14, 3, 2);
        Long old = member(true, cutoff.minusDays(1));
        List<Long> protectedIds = List.of(member(false, cutoff.minusDays(1)),
                member(true, cutoff.plusDays(1)), member(true, cutoff), member(true, null));
        var execution = jobOperator.start(memberDeleteJob, new JobParametersBuilder()
                .addString("cutoff", cutoff.toString()).addLong("chunkSize", 2L).toJobParameters());
        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(members.findById(old)).isEmpty();
        assertThat(members.findAllById(protectedIds)).hasSize(4);
    }

    @Test
    void writerRechecksEligibilityEvenWhenReaderAlreadySelectedMember() {
        LocalDateTime cutoff = LocalDateTime.of(2026, 10, 14, 3, 3);
        Long recovered = member(true, cutoff.minusDays(1));
        Long deletedAgain = member(true, cutoff.minusDays(1));
        Long eligible = member(true, cutoff.minusDays(1));
        Long survivor = member(false, null);
        List<RelatedRow> recoveredReferences = externalReferences(recovered, survivor);
        List<RelatedRow> deletedAgainReferences = externalReferences(deletedAgain, survivor);
        List<RelatedRow> eligibleReferences = externalReferences(eligible, survivor);
        // These IDs represent the reader's snapshot before recovery/new withdrawal.
        List<Long> selectedIds = List.of(recovered, deletedAgain, eligible);
        jdbc.update("UPDATE member SET is_delete = false, deleted_at = NULL WHERE id = ?", recovered);
        jdbc.update("UPDATE member SET deleted_at = ? WHERE id = ?", cutoff.plusDays(1), deletedAgain);
        new TransactionTemplate(transactionManager).executeWithoutResult(status ->
                new MemberHardDeleteChunkEvent(selectedIds, cutoff).publish(eventPublisher));
        assertThat(members.findAllById(selectedIds)).extracting(Member::getId)
                .containsExactlyInAnyOrder(recovered, deletedAgain);
        assertRelatedRows(recoveredReferences, true);
        assertRelatedRows(deletedAgainReferences, true);
        assertRelatedRows(eligibleReferences, false);
        assertNoOrphanedExternalReferences();
    }

    @Test
    void deletingBoardOwnerClearsChatReferencesAndPreservesOtherMembersRoom() {
        LocalDateTime cutoff = LocalDateTime.of(2026, 11, 10, 0, 0);
        Long ownerId = member(true, cutoff.minusDays(1));
        Long requesterId = member(false, null);
        Long requesteeId = member(false, null);
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            RoommateBoard board = RoommateBoard.builder().memberId(entityManager.find(Member.class, ownerId).getId())
                    .roomTypeId(first(RoomType.class).getId()).regionId(first(Region.class).getId()).build();
            entityManager.persist(board);
            RoommateBoard survivingBoard = RoommateBoard.builder().memberId(requesterId)
                    .roomTypeId(board.getRoomTypeId()).regionId(board.getRegionId()).build();
            entityManager.persist(survivingBoard);
            RoommateBoardInterest ownerInterest = RoommateBoardInterest.builder()
                    .memberId(ownerId).roommateBoard(survivingBoard).build();
            RoommateBoardInterest interestInDeletedBoard = RoommateBoardInterest.builder()
                    .memberId(requesterId).roommateBoard(board).build();
            RoommateBoardInterest survivingInterest = RoommateBoardInterest.builder()
                    .memberId(requesteeId).roommateBoard(survivingBoard).build();
            File file = first(File.class);
            RoommateBoardFile boardFile = RoommateBoardFile.builder()
                    .roommateBoard(board).fileId(file.getId()).isThumbnail(true).build();
            RoommateBoardOption boardOption = RoommateBoardOption.builder()
                    .roommateBoard(board).roomExtraOptionId(first(RoomExtraOption.class).getId()).build();
            RoommateBoardDeclaration report = RoommateBoardDeclaration.builder()
                    .memberId(requesterId).roommateBoardId(board.getId()).build();
            for (Object row : List.of(ownerInterest, interestInDeletedBoard, survivingInterest, boardFile, boardOption, report)) {
                entityManager.persist(row);
            }
            ChattingRequired request = ChattingRequired.builder().requesterId(requesterId).requesteeId(requesteeId)
                    .roommateBoardId(board.getId()).status(ChattingRequiredStatus.ACCEPTED).build();
            entityManager.persist(request);
            ChattingRoom room = ChattingRoom.builder().chattingRequired(request).build();
            entityManager.persist(room);
            ChatRoomMember ownerMembership = ChatRoomMember.of(room, ownerId);
            ChatRoomMessage ownerMessage = ChatRoomMessage.builder().chattingRoom(room).memberId(ownerId)
                    .contents("deleted member message").type(MessageType.TEXT).build();
            ChatRoomMessage survivingMessage = ChatRoomMessage.builder().chattingRoom(room).memberId(requesterId)
                    .contents("surviving message").type(MessageType.TEXT).build();
            entityManager.persist(ownerMembership);
            entityManager.persist(ownerMessage);
            entityManager.persist(survivingMessage);
            ChatRoomFile attachment = ChatRoomFile.builder().chatRoomMessage(ownerMessage).build();
            entityManager.persist(attachment);
            entityManager.flush();

            memberService.hardDeleteMember(List.of(ownerId), cutoff);
            entityManager.clear();

            assertThat(entityManager.find(Member.class, ownerId)).isNull();
            assertThat(entityManager.find(RoommateBoard.class, board.getId())).isNull();
            assertThat(entityManager.find(RoommateBoardInterest.class, ownerInterest.getId())).isNull();
            assertThat(entityManager.find(RoommateBoardInterest.class, interestInDeletedBoard.getId())).isNull();
            assertThat(entityManager.find(RoommateBoardFile.class, boardFile.getId())).isNull();
            assertThat(entityManager.find(RoommateBoardOption.class, boardOption.getId())).isNull();
            assertThat(entityManager.find(RoommateBoardDeclaration.class, report.getId())).isNull();
            assertThat(entityManager.find(RoommateBoard.class, survivingBoard.getId())).isNotNull();
            assertThat(entityManager.find(RoommateBoardInterest.class, survivingInterest.getId())).isNotNull();
            assertThat(entityManager.find(File.class, file.getId())).isNotNull();
            assertThat(entityManager.find(ChattingRoom.class, room.getId())).isNotNull();
            assertThat(entityManager.find(ChattingRequired.class, request.getId()).getRoommateBoardId()).isNull();
            assertThat(entityManager.find(ChatRoomMember.class, ownerMembership.getId())).isNull();
            assertThat(entityManager.find(ChatRoomMessage.class, ownerMessage.getId())).isNull();
            assertThat(entityManager.find(ChatRoomFile.class, attachment.getId())).isNull();
            assertThat(entityManager.find(ChatRoomMessage.class, survivingMessage.getId())).isNotNull();
        });
    }

    @Test
    void deletionCleanupPreservesUnrelatedRoommateRecordsAndAlarms() {
        new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
            Member target = entityManager.find(Member.class, member(false, null));
            Member firstSurvivor = entityManager.find(Member.class, member(false, null));
            Member secondSurvivor = entityManager.find(Member.class, member(false, null));
            Long unrelatedRoomId = persistChatRoom(firstSurvivor.getId(), secondSurvivor.getId());
            Long selectedRoomId = persistChatRoom(firstSurvivor.getId(), secondSurvivor.getId());

            List<RoommateMatchingRequired> requests = List.of(
                    RoommateMatchingRequired.builder().requesterId(target.getId()).requesteeId(firstSurvivor.getId())
                            .chattingRoomId(unrelatedRoomId).status(RoommateRequiredStatus.ACCEPTED).build(),
                    RoommateMatchingRequired.builder().requesterId(firstSurvivor.getId()).requesteeId(target.getId())
                            .chattingRoomId(unrelatedRoomId).status(RoommateRequiredStatus.ACCEPTED).build(),
                    RoommateMatchingRequired.builder().requesterId(firstSurvivor.getId()).requesteeId(secondSurvivor.getId())
                            .chattingRoomId(selectedRoomId).status(RoommateRequiredStatus.ACCEPTED).build(),
                    RoommateMatchingRequired.builder().requesterId(firstSurvivor.getId()).requesteeId(secondSurvivor.getId())
                            .chattingRoomId(unrelatedRoomId).status(RoommateRequiredStatus.ACCEPTED).build());
            RoommateCalendarCategory category = RoommateCalendarCategory.builder().name("삭제 검증").build();
            entityManager.persist(category);
            List<Long> selectedCalendarIds = new ArrayList<>();
            List<Long> preservedCalendarIds = new ArrayList<>();
            List<Long> selectedAlarmIds = new ArrayList<>();
            List<Long> preservedAlarmIds = new ArrayList<>();
            LocalDateTime start = LocalDateTime.of(2026, 11, 17, 10, 0);
            for (int index = 0; index < requests.size(); index++) {
                RoommateMatchingRequired request = requests.get(index);
                entityManager.persist(request);
                MyRoommate roommate = MyRoommate.builder().roommateMatchingRequired(request).build();
                entityManager.persist(roommate);
                RoommateMatchingRequiredAlarm requestAlarm = RoommateMatchingRequiredAlarm.builder()
                        .memberId(secondSurvivor.getId()).roommateMatchingRequiredId(request.getId())
                        .title("요청 알림").contents("내용").isRead(false)
                        .expiredAt(start.plusDays(1)).type(AlarmType.ROOM_MATCHING).build();
                entityManager.persist(requestAlarm);
                (index < 3 ? selectedAlarmIds : preservedAlarmIds).add(requestAlarm.getId());

                List<Long> calendarOwnerIds = index < 3 ? List.of(secondSurvivor.getId()) : List.of(target.getId(), secondSurvivor.getId());
                for (Long ownerId : calendarOwnerIds) {
                    RoommateCalendar calendar = RoommateCalendar.builder().myRoommate(roommate).memberId(ownerId)
                            .roommateCalendarCategory(category).title("일정").startDate(start).endDate(start.plusHours(1))
                            .isAllDay(false).build();
                    entityManager.persist(calendar);
                    RoommateCalendarAlarm calendarAlarm = RoommateCalendarAlarm.builder()
                            .memberId(secondSurvivor.getId()).roommateCalendarId(calendar.getId())
                            .title("일정 알림").contents("내용").isRead(false)
                            .expiredAt(start.plusDays(1)).type(AlarmType.ROOMMATE_CALENDAR).build();
                    entityManager.persist(calendarAlarm);
                    if (index < 3 || ownerId.equals(target.getId())) {
                        selectedCalendarIds.add(calendar.getId());
                        selectedAlarmIds.add(calendarAlarm.getId());
                    } else {
                        preservedCalendarIds.add(calendar.getId());
                        preservedAlarmIds.add(calendarAlarm.getId());
                    }
                }
            }
            RoommateCalendar preservedCalendar = entityManager.find(RoommateCalendar.class, preservedCalendarIds.getFirst());
            RoommateCalendarMember removedParticipant = RoommateCalendarMember.of(preservedCalendar, target.getId());
            RoommateCalendarMember preservedParticipant = RoommateCalendarMember.of(preservedCalendar, secondSurvivor.getId());
            RoommateHouseRule removedRule = RoommateHouseRule.builder().myRoommate(preservedCalendar.getMyRoommate())
                    .memberId(target.getId()).title("삭제할 규칙").build();
            RoommateHouseRule preservedRule = RoommateHouseRule.builder().myRoommate(preservedCalendar.getMyRoommate())
                    .memberId(secondSurvivor.getId()).title("유지할 규칙").build();
            entityManager.persist(removedParticipant);
            entityManager.persist(preservedParticipant);
            entityManager.persist(removedRule);
            entityManager.persist(preservedRule);
            entityManager.flush();

            RoommateDeletionIdsQueryEvent event = new RoommateDeletionIdsQueryEvent(
                    List.of(target.getId()), List.of(selectedRoomId));
            eventPublisher.publishEvent(event);
            assertThat(event.getMatchingRequestIds()).containsExactlyInAnyOrder(
                    requests.get(0).getId(), requests.get(1).getId(), requests.get(2).getId());
            assertThat(event.getCalendarIds()).containsExactlyInAnyOrderElementsOf(selectedCalendarIds);

            RoommateDeletionIdsQueryEvent empty = new RoommateDeletionIdsQueryEvent(List.of(), List.of());
            eventPublisher.publishEvent(empty);
            assertThat(empty.getMatchingRequestIds()).isEmpty();
            assertThat(empty.getCalendarIds()).isEmpty();

            alarmService.deleteForMembers(List.of(target.getId()), List.of(), event.getMatchingRequestIds(), event.getCalendarIds());
            entityManager.clear();
            selectedAlarmIds.forEach(id -> assertThat(entityManager.find(Alarm.class, id)).isNull());
            preservedAlarmIds.forEach(id -> assertThat(entityManager.find(Alarm.class, id)).isNotNull());
            requests.forEach(request -> assertThat(entityManager.find(RoommateMatchingRequired.class, request.getId())).isNotNull());

            roommateMatchingRequiredService.deleteForMembers(List.of(target.getId()), List.of(selectedRoomId), List.of());
            entityManager.clear();
            event.getMatchingRequestIds().forEach(id -> assertThat(entityManager.find(RoommateMatchingRequired.class, id)).isNull());
            assertThat(entityManager.find(RoommateMatchingRequired.class, requests.getLast().getId())).isNotNull();
            selectedCalendarIds.forEach(id -> assertThat(entityManager.find(RoommateCalendar.class, id)).isNull());
            assertThat(entityManager.find(RoommateCalendar.class, preservedCalendar.getId())).isNotNull();
            assertThat(entityManager.find(RoommateCalendarMember.class, removedParticipant.getId())).isNull();
            assertThat(entityManager.find(RoommateCalendarMember.class, preservedParticipant.getId())).isNotNull();
            assertThat(entityManager.find(RoommateHouseRule.class, removedRule.getId())).isNull();
            assertThat(entityManager.find(RoommateHouseRule.class, preservedRule.getId())).isNotNull();
            transaction.setRollbackOnly();
        });
    }

    private Long persistChatRoom(Long requesterId, Long requesteeId) {
        ChattingRequired request = ChattingRequired.builder().requesterId(requesterId).requesteeId(requesteeId)
                .status(ChattingRequiredStatus.ACCEPTED).build();
        entityManager.persist(request);
        ChattingRoom room = ChattingRoom.builder().chattingRequired(request).build();
        entityManager.persist(room);
        return room.getId();
    }

    private Map<String, Long> externalReferenceCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        EXTERNAL_REFERENCE_TABLES.forEach(table ->
                counts.put(table, jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class)));
        return counts;
    }

    private void assertNoOrphanedExternalReferences() {
        for (String[] reference : new String[][]{
                {"roommate_board", "member_id", "member"},
                {"roommate_board", "room_type_id", "room_type"},
                {"roommate_board", "region_id", "region"},
                {"roommate_board_interest", "member_id", "member"},
                {"roommate_board_interest", "roommate_board_id", "roommate_board"},
                {"roommate_board_file", "roommate_board_id", "roommate_board"},
                {"roommate_board_file", "file_id", "file"},
                {"roommate_board_option", "roommate_board_id", "roommate_board"},
                {"roommate_board_option", "room_extra_option_id", "room_extra_option"},
                {"chatting_required", "requester", "member"},
                {"chatting_required", "requestee", "member"},
                {"chatting_required", "roommate_board_id", "roommate_board"},
                {"chat_room_member", "member_id", "member"},
                {"chat_room_message", "member_id", "member"},
                {"chatting_score", "member_life_pattern_log_degree_id", "member_life_pattern_log_degree"},
                {"roommate_matching_required", "chatting_room_id", "chatting_room"},
                {"roommate_score", "chatting_score_id", "chatting_score"},
                {"alarm", "member_id", "member"},
                {"alarm_setting", "member_id", "member"},
                {"notification_alarm", "alarm_id", "alarm"},
                {"chatting_required_alarm", "chatting_required_id", "chatting_required"},
                {"roommate_matching_required_alarm", "roommate_matching_required_id", "roommate_matching_required"},
                {"roommate_calendar_alarm", "roommate_calendar_id", "roommate_calendar"},
                {"roommate_calendar", "member_id", "member"},
                {"roommate_calendar_member", "member_id", "member"},
                {"roommate_calendar_member", "my_roommate_id", "roommate_calendar"},
                {"roommate_house_rule", "member_id", "member"},
                {"member_declaration", "reporter_id", "member"},
                {"member_declaration", "reported_id", "member"},
                {"roommate_board_declaration", "member_id", "member"},
                {"roommate_board_declaration", "roommate_board_id", "roommate_board"},
                {"inquiry", "member_id", "member"}, {"inquiry_comment", "member_id", "member"},
                {"inquiry_comment", "inquiry_id", "inquiry"},
                {"authentication", "member_id", "member"},
                {"authentication_approve", "authentication_id", "authentication"},
                {"member_agreement", "member_id", "member"},
                {"member_life_pattern", "member_id", "member"},
                {"member_life_pattern_log", "member_id", "member"},
                {"preference_condition", "member_id", "member"},
                {"preference_condition_log", "member_id", "member"},
                {"preference_condition_weight", "member_id", "member"},
                {"preference_condition_weight_log", "member_id", "member"}}) {
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM " + reference[0] + " child WHERE child."
                    + reference[1] + " IS NOT NULL AND NOT EXISTS (SELECT 1 FROM " + reference[2]
                    + " parent WHERE parent.id = child." + reference[1] + ")", Long.class))
                    .as("%s.%s must reference an existing %s", (Object[]) reference).isZero();
        }
    }

    private List<RelatedRow> externalReferences(Long memberId, Long survivorId) {
        return new TransactionTemplate(transactionManager).execute(status -> {
            LifePatternInformation information = first(LifePatternInformation.class);
            AgreementLog agreementLog = first(AgreementLog.class);
            InquiryCategory category = first(InquiryCategory.class);
            RoomType roomType = first(RoomType.class);
            Region region = first(Region.class);

            RoommateBoard ownedBoard = RoommateBoard.builder().memberId(entityManager.find(Member.class, memberId).getId())
                    .roomTypeId(roomType.getId()).regionId(region.getId()).build();
            RoommateBoard survivingBoard = RoommateBoard.builder().memberId(entityManager.find(Member.class, survivorId).getId())
                    .roomTypeId(roomType.getId()).regionId(region.getId()).build();
            entityManager.persist(ownedBoard);
            entityManager.persist(survivingBoard);

            MemberDeclaration submittedReport = MemberDeclaration.builder().reporterId(memberId).reportedId(survivorId).build();
            MemberDeclaration receivedReport = MemberDeclaration.builder().reporterId(survivorId).reportedId(memberId).build();
            RoommateBoardDeclaration submittedBoardReport = RoommateBoardDeclaration.builder()
                    .memberId(memberId).roommateBoardId(survivingBoard.getId()).build();
            RoommateBoardDeclaration receivedBoardReport = RoommateBoardDeclaration.builder()
                    .memberId(survivorId).roommateBoardId(ownedBoard.getId()).build();

            Inquiry ownedInquiry = Inquiry.builder().memberId(memberId).inquiryCategory(category).contents("owned inquiry").build();
            Inquiry survivingInquiry = Inquiry.builder().memberId(survivorId).inquiryCategory(category).contents("surviving inquiry").build();
            entityManager.persist(ownedInquiry);
            entityManager.persist(survivingInquiry);
            InquiryComment receivedComment = InquiryComment.builder().memberId(survivorId).inquiry(ownedInquiry).contents("reply").build();
            InquiryComment submittedComment = InquiryComment.builder().memberId(memberId).inquiry(survivingInquiry).contents("reply").build();

            Authentication authentication = Authentication.builder().memberId(memberId).type(AuthenticationType.STUDENT)
                    .email("batch@example.com").code("123456").build();
            entityManager.persist(authentication);
            AuthenticationApprove approve = AuthenticationApprove.builder().authentication(authentication).status(ApproveType.ACCEPTED).build();
            MemberAgreement agreement = MemberAgreement.builder().memberId(memberId).agreementLog(agreementLog).isAgreed(true).build();

            MemberLifePatternLogDegree lifestyleDegree = MemberLifePatternLogDegree.builder().degree(1L).build();
            PreferenceConditionLogDegree conditionDegree = PreferenceConditionLogDegree.builder().degree(1L).build();
            PreferenceConditionWeightLogDegree weightDegree = PreferenceConditionWeightLogDegree.builder().degree(1L).build();
            entityManager.persist(lifestyleDegree);
            entityManager.persist(conditionDegree);
            entityManager.persist(weightDegree);
            MemberLifePattern lifestyle = MemberLifePattern.builder().memberId(memberId).lifePatternInformation(information).build();
            MemberLifePatternLog lifestyleLog = MemberLifePatternLog.builder().memberId(memberId).lifePatternInformation(information)
                    .memberLifePatternLogDegree(lifestyleDegree).build();
            PreferenceCondition condition = PreferenceCondition.builder().memberId(memberId).lifePatternInformation(information).build();
            PreferenceConditionLog conditionLog = PreferenceConditionLog.builder().memberId(memberId).lifePatternInformation(information)
                    .preferenceConditionLogDegree(conditionDegree).build();
            PreferenceConditionWeight weight = PreferenceConditionWeight.builder().memberId(memberId).lifePattern(information.getLifePattern()).build();
            PreferenceConditionWeightLog weightLog = PreferenceConditionWeightLog.builder().memberId(memberId).lifePattern(information.getLifePattern())
                    .preferenceConditionWeightLogDegree(weightDegree).build();
            List.of(submittedReport, receivedReport, submittedBoardReport, receivedBoardReport, receivedComment, submittedComment,
                    approve, agreement, lifestyle, lifestyleLog, condition, conditionLog, weight, weightLog).forEach(entityManager::persist);
            Alarm ownAlarm = Alarm.builder().memberId(memberId).title("batch alarm")
                    .type(AlarmType.DEFAULT).expiredAt(LocalDateTime.now().plusDays(1)).build();
            AlarmSetting setting = AlarmSetting.builder().memberId(memberId)
                    .alarmSettingType(AlarmSettingType.NOTIFICATION).build();
            Notification notice = Notification.builder().memberId(survivorId)
                    .title("batch notice").contents("notice").build();
            entityManager.persist(ownAlarm);
            entityManager.persist(setting);
            entityManager.persist(notice);
            NotificationAlarm noticeLink = NotificationAlarm.builder().alarm(ownAlarm).notification(notice).build();
            entityManager.persist(noticeLink);
            entityManager.flush();
            return List.of(
                    new RelatedRow("alarm", "id", ownAlarm.getId()),
                    new RelatedRow("alarm_setting", "id", setting.getId()),
                    new RelatedRow("notification_alarm", "id", noticeLink.getId()),
                    new RelatedRow("member_declaration", "id", submittedReport.getId()),
                    new RelatedRow("member_declaration", "id", receivedReport.getId()),
                    new RelatedRow("roommate_board_declaration", "id", submittedBoardReport.getId()),
                    new RelatedRow("roommate_board_declaration", "id", receivedBoardReport.getId()),
                    new RelatedRow("inquiry", "id", ownedInquiry.getId()),
                    new RelatedRow("inquiry_comment", "id", receivedComment.getId()),
                    new RelatedRow("inquiry_comment", "id", submittedComment.getId()),
                    new RelatedRow("authentication", "id", authentication.getId()),
                    new RelatedRow("authentication_approve", "authentication_id", approve.getId()),
                    new RelatedRow("member_agreement", "id", agreement.getId()),
                    new RelatedRow("member_life_pattern", "id", lifestyle.getId()),
                    new RelatedRow("member_life_pattern_log", "id", lifestyleLog.getId()),
                    new RelatedRow("preference_condition", "id", condition.getId()),
                    new RelatedRow("preference_condition_log", "id", conditionLog.getId()),
                    new RelatedRow("preference_condition_weight", "id", weight.getId()),
                    new RelatedRow("preference_condition_weight_log", "id", weightLog.getId()));
        });
    }

    private <T> T first(Class<T> type) {
        return entityManager.createQuery("SELECT item FROM " + type.getSimpleName() + " item", type)
                .setMaxResults(1).getSingleResult();
    }

    private void assertRelatedRows(List<RelatedRow> rows, boolean present) {
        rows.forEach(row -> assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM " + row.table()
                + " WHERE " + row.idColumn() + " = ?", Long.class, row.id()))
                .as("%s row %s must be %s", row.table(), row.id(), present ? "preserved" : "deleted")
                .isEqualTo(present ? 1L : 0L));
    }

    private record RelatedRow(String table, String idColumn, Long id) {}

    private Long member(boolean deleted, LocalDateTime deletedAt) {
        return members.save(Member.builder().providerType(LoginProviderType.KAKAO)
                .providerId(UUID.randomUUID().toString()).role(MemberRole.USER)
                .isDelete(deleted).deletedAt(deletedAt).build()).getId();
    }

}
