package org.example.knockin.global.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.example.knockin.global.event.InitializeSeedDataEvent;
import org.example.knockin.support.IsolatedExternalServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@IsolatedExternalServices
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:seed-alarm-regression;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.batch.job.enabled=false",
        "seed.load-test.records-per-entity=3",
        "logging.level.org.hibernate.SQL=WARN"
})
@ActiveProfiles("test")
class SeedAlarmIntegrationTest {
    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Test
    void skipsInitializationWhenAgreementsAlreadyExist() {
        Long agreementCount = jdbc.queryForObject("SELECT COUNT(*) FROM agreement", Long.class);
        Long memberCount = jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class);

        assertThat(new InitializeSeedDataEvent().publish(eventPublisher)).isTrue();

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM agreement", Long.class)).isEqualTo(agreementCount);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM member", Long.class)).isEqualTo(memberCount);
    }

    @Test
    void roommateReferencesUsePersistedChatIds() {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM chatting_required r
                JOIN roommate_board b ON b.id = r.roommate_board_id
                WHERE b.title LIKE '부하 테스트 게시글 %'
                """, Long.class)).isEqualTo(3L);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM chatting_score s
                LEFT JOIN member_life_pattern_log_degree d ON d.id = s.member_life_pattern_log_degree_id
                WHERE d.id IS NULL
                """, Long.class)).isZero();
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM roommate_matching_required r
                LEFT JOIN chatting_room c ON c.id = r.chatting_room_id
                WHERE c.id IS NULL
                """, Long.class)).isZero();
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM roommate_score r
                LEFT JOIN chatting_score c ON c.id = r.chatting_score_id
                WHERE c.id IS NULL
                """, Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM roommate_score", Long.class)).isGreaterThanOrEqualTo(3L);
    }

    @Test
    void baseCalendarIncludesOneSharedAllDayScheduleForTheNextDay() {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(DISTINCT m.member_id)
                FROM roommate_calendar c
                JOIN roommate_calendar_member m ON m.my_roommate_id = c.id
                JOIN roommate_calendar cleaning ON cleaning.my_roommate_id = c.my_roommate_id
                WHERE cleaning.title = '거실 및 주방 청소'
                  AND c.is_all_day = TRUE
                  AND c.start_date = CAST(cleaning.start_date AS DATE) + INTERVAL '1' DAY
                  AND c.end_date = c.start_date
                GROUP BY c.id
                """, Long.class)).isEqualTo(2L);
    }

    @Test
    void timedCalendarsUseTheirStartForRepeatAndExcludedDates() {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM roommate_calendar c
                JOIN repeat_roommate_calendar r ON r.roommate_calendar_id = c.id
                JOIN exclude_roommate_calendar e ON e.repeat_roommate_calendar_id = r.id
                WHERE c.is_all_day = FALSE
                  AND r.end_date = c.start_date + INTERVAL '3' MONTH
                  AND e.exclude_at = c.start_date + INTERVAL '7' DAY
                """, Long.class)).isEqualTo(4L); // 기본 일정 1건과 부하 테스트 일정 3건
    }

    @Test
    void loadTestAlarmsReferencePersistedRequestsAndCalendars() {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM roommate_matching_required_alarm a
                JOIN alarm base ON base.id = a.id
                JOIN roommate_matching_required r ON r.id = a.roommate_matching_required_id
                WHERE base.title = '부하 테스트 매칭 알림' AND base.member_id = r.requester_id
                """, Long.class)).isEqualTo(3L);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM roommate_calendar_alarm a
                JOIN alarm base ON base.id = a.id
                JOIN roommate_calendar c ON c.id = a.roommate_calendar_id
                WHERE base.title = '부하 테스트 일정 알림' AND base.member_id = c.member_id
                """, Long.class)).isEqualTo(3L);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM chatting_required_alarm a
                JOIN alarm base ON base.id = a.id
                JOIN chatting_required r ON r.id = a.chatting_required_id
                WHERE base.title = '부하 테스트 채팅 알림'
                """, Long.class)).isEqualTo(3L);
    }
}
