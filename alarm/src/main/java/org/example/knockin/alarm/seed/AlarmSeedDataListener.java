package org.example.knockin.alarm.seed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSetting;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.ChattingRequiredAlarm;
import org.example.knockin.alarm.entity.Notification;
import org.example.knockin.alarm.entity.NotificationAlarm;
import org.example.knockin.alarm.entity.RoommateCalendarAlarm;
import org.example.knockin.alarm.entity.RoommateMatchingRequiredAlarm;
import org.example.knockin.alarm.repository.AlarmRepository;
import org.example.knockin.alarm.repository.AlarmSettingRepository;
import org.example.knockin.alarm.repository.ChattingRequiredAlarmRepository;
import org.example.knockin.alarm.repository.NotificationAlarmRepository;
import org.example.knockin.alarm.repository.NotificationRepository;
import org.example.knockin.alarm.repository.RoommateCalendarAlarmRepository;
import org.example.knockin.alarm.repository.RoommateMatchingRequiredAlarmRepository;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class AlarmSeedDataListener {

    private final AlarmSettingRepository alarmSettingRepository;
    private final AlarmRepository alarmRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationAlarmRepository notificationAlarmRepository;
    private final ChattingRequiredAlarmRepository chattingRequiredAlarmRepository;
    private final RoommateMatchingRequiredAlarmRepository roommateMatchingRequiredAlarmRepository;
    private final RoommateCalendarAlarmRepository roommateCalendarAlarmRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateAlarms event) {
        SeedDataEvents.Members members = event.getMembers();
        SeedDataEvents.ChatIds chat = event.getChat();
        SeedDataEvents.MatchIds match = event.getMatch();

        AlarmSetting setting1 = AlarmSetting.builder()
                .memberId(members.firstUserId())
                .alarmSettingType(AlarmSettingType.NOTIFICATION)
                .isEnabled(true)
                .build();
        alarmSettingRepository.save(setting1);

        Alarm alarm1 = Alarm.builder()
                .memberId(members.firstUserId())
                .title("채팅 알림")
                .contents("이인인 님으로부터 새로운 메시지가 도착했습니다.")
                .expiredAt(LocalDateTime.now().plusDays(30))
                .isRead(false)
                .build();
        alarmRepository.save(alarm1);

        Notification notice1 = Notification.builder()
                .memberId(members.adminId())
                .title("서비스 정기 점검 안내")
                .contents("안정적인 서비스 환경 조성을 위한 시스템 정기 점검이 수행됩니다.")
                .isDeleted(false)
                .build();
        notificationRepository.save(notice1);

        notificationAlarmRepository.save(NotificationAlarm.builder().alarm(alarm1).notification(notice1).build());
        chattingRequiredAlarmRepository.save(ChattingRequiredAlarm.builder().memberId(members.firstUserId()).title("채팅 신청 알림").expiredAt(LocalDateTime.now().plusDays(30)).chattingRequiredId(chat.requestId()).build());
        roommateMatchingRequiredAlarmRepository.save(RoommateMatchingRequiredAlarm.builder().memberId(members.firstUserId()).title("매칭 확정 알림").expiredAt(LocalDateTime.now().plusDays(30)).roommateMatchingRequiredId(match.requestId()).build());
        roommateCalendarAlarmRepository.save(RoommateCalendarAlarm.builder().memberId(members.firstUserId()).title("일정 알림").expiredAt(LocalDateTime.now().plusDays(30)).roommateCalendarId(match.calendarId()).build());

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadAlarms event) {
        List<Long> memberIds = event.getMemberIds();
        Long adminId = event.getAdminId();
        List<SeedDataEvents.ChatIds> chats = event.getChats();
        List<SeedDataEvents.MatchIds> matches = event.getMatches();

        int recordCount = memberIds.size();

        List<AlarmSetting> alarmSettings = new ArrayList<>(recordCount);
        List<Alarm> alarms = new ArrayList<>(recordCount);
        List<Notification> notifications = new ArrayList<>(recordCount);
        List<NotificationAlarm> notificationAlarms = new ArrayList<>(recordCount);
        List<ChattingRequiredAlarm> chattingAlarms = new ArrayList<>(recordCount);
        List<RoommateMatchingRequiredAlarm> matchingAlarms = new ArrayList<>(recordCount);
        List<RoommateCalendarAlarm> calendarAlarms = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            Long memberId = memberIds.get(i);
            alarmSettings.add(AlarmSetting.builder().memberId(memberId)
                    .alarmSettingType(AlarmSettingType.NOTIFICATION).isEnabled(true).build());
            Alarm alarm = Alarm.builder().memberId(memberId).title("부하 테스트 알림 " + (i + 1))
                    .contents("nGrinder 알림 조회 테스트 데이터입니다.")
                    .expiredAt(LocalDateTime.now().plusDays(30)).isRead(false).build();
            alarms.add(alarm);
            Notification notification = Notification.builder().memberId(adminId)
                    .title("부하 테스트 공지 " + (i + 1)).contents("nGrinder 공지 조회 테스트 데이터입니다.")
                    .isDeleted(false).build();
            notifications.add(notification);
            notificationAlarms.add(NotificationAlarm.builder().alarm(alarm).notification(notification).build());
            chattingAlarms.add(ChattingRequiredAlarm.builder().memberId(memberId).title("부하 테스트 채팅 알림")
                    .expiredAt(LocalDateTime.now().plusDays(30)).chattingRequiredId(chats.get(i).requestId()).build());
            matchingAlarms.add(RoommateMatchingRequiredAlarm.builder()
                    .memberId(memberId).title("부하 테스트 매칭 알림")
                    .expiredAt(LocalDateTime.now().plusDays(30))
                    .roommateMatchingRequiredId(matches.get(i).requestId()).build());
            calendarAlarms.add(RoommateCalendarAlarm.builder()
                    .memberId(memberId).title("부하 테스트 일정 알림")
                    .expiredAt(LocalDateTime.now().plusDays(30))
                    .roommateCalendarId(matches.get(i).calendarId()).build());
        }

        alarmSettingRepository.saveAll(alarmSettings);
        alarmRepository.saveAll(alarms);
        notificationRepository.saveAll(notifications);
        notificationAlarmRepository.saveAll(notificationAlarms);
        chattingRequiredAlarmRepository.saveAll(chattingAlarms);
        roommateMatchingRequiredAlarmRepository.saveAll(matchingAlarms);
        roommateCalendarAlarmRepository.saveAll(calendarAlarms);

        event.complete(true);
    }
}
