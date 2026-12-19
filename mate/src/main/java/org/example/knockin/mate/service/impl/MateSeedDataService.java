package org.example.knockin.mate.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.mate.entity.ExcludeRoommateCalendar;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import org.example.knockin.mate.entity.RepeatType;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarMember;
import org.example.knockin.mate.entity.RoommateHouseRule;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.mate.entity.RoommateScore;
import org.example.knockin.mate.repository.ExcludeRoommateCalendarRepository;
import org.example.knockin.mate.repository.MyRoommateRepository;
import org.example.knockin.mate.repository.RepeatRoommateCalendarRepository;
import org.example.knockin.mate.repository.RoommateCalendarCategoryRepository;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepository;
import org.example.knockin.mate.repository.RoommateCalendarRepository;
import org.example.knockin.mate.repository.RoommateHouseRuleRepository;
import org.example.knockin.mate.repository.RoommateMatchingRequiredRepository;
import org.example.knockin.mate.repository.RoommateScoreRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class MateSeedDataService {

    private final RoommateMatchingRequiredRepository roommateMatchingRequiredRepository;
    private final MyRoommateRepository myRoommateRepository;
    private final RoommateHouseRuleRepository roommateHouseRuleRepository;
    private final RoommateCalendarCategoryRepository roommateCalendarCategoryRepository;
    private final RoommateCalendarRepository roommateCalendarRepository;
    private final RoommateCalendarMemberRepository roommateCalendarMemberRepository;
    private final RoommateScoreRepository roommateScoreRepository;
    private final RepeatRoommateCalendarRepository repeatRoommateCalendarRepository;
    private final ExcludeRoommateCalendarRepository excludeRoommateCalendarRepository;

    public SeedDataEvents.MatchIds createMatches(SeedDataEvents.Members members, SeedDataEvents.ChatIds chat) {

        Long firstUserId = members.firstUserId();
        Long secondUserId = members.secondUserId();

        RoommateMatchingRequired matchingReq = RoommateMatchingRequired.builder()
                .requesterId(secondUserId)
                .requesteeId(firstUserId)
                .chattingRoomId(chat.roomId())
                .status(RoommateRequiredStatus.ACCEPTED)
                .build();
        roommateMatchingRequiredRepository.save(matchingReq);

        MyRoommate myRoommate = MyRoommate.builder()
                .roommateMatchingRequired(matchingReq)
                .isDeleted(false)
                .build();
        myRoommateRepository.save(myRoommate);

        roommateScoreRepository.save(RoommateScore.builder()
                .myRoommate(myRoommate)
                .chattingScoreId(chat.scoreId())
                .build());

        // 17. 룸메이트 하우스 룰 (RoommateHouseRule)
        RoommateHouseRule rule1 = RoommateHouseRule.builder()
                .memberId(firstUserId)
                .myRoommate(myRoommate)
                .title("청소 규칙")
                .contents("화장실 청소는 매주 토요일 교대로 진행합니다.")
                .isDeleted(false)
                .build();
        RoommateHouseRule rule2 = RoommateHouseRule.builder()
                .memberId(firstUserId)
                .myRoommate(myRoommate)
                .title("소음 지정")
                .contents("밤 11시 이후 이어폰 착용 필수!")
                .isDeleted(false)
                .build();
        roommateHouseRuleRepository.saveAll(List.of(rule1, rule2));

        // 18. 룸메이트 캘린더 카테고리, 캘린더, 캘린더 참여자, 반복 및 예외 (CalendarCategory, Calendar, Member, Repeat, Exclude)
        RoommateCalendarCategory calCat = RoommateCalendarCategory.builder()
                .name("집안일")
                .build();
        roommateCalendarCategoryRepository.save(calCat);

        LocalDateTime startDate = calendarStart();
        RoommateCalendar calendar = RoommateCalendar.builder()
                .myRoommate(myRoommate)
                .memberId(firstUserId)
                .roommateCalendarCategory(calCat)
                .title("거실 및 주방 청소")
                .contents("주말 맞이 대청소")
                .startDate(startDate)
                .endDate(startDate.plusHours(2))
                .isAllDay(false)
                .build();

        LocalDateTime tomorrow = startDate.toLocalDate().plusDays(1).atStartOfDay();
        RoommateCalendar allDayCalendar = RoommateCalendar.builder()
                .myRoommate(myRoommate)
                .memberId(firstUserId)
                .roommateCalendarCategory(calCat)
                .title("냉장고 정리의 날")
                .contents("유통기한이 지난 식재료 정리")
                .startDate(tomorrow)
                .endDate(tomorrow)
                .isAllDay(true)
                .build();
        roommateCalendarRepository.saveAll(List.of(calendar, allDayCalendar));
        roommateCalendarMemberRepository.saveAll(List.of(
                RoommateCalendarMember.of(calendar, firstUserId),
                RoommateCalendarMember.of(calendar, secondUserId),
                RoommateCalendarMember.of(allDayCalendar, firstUserId),
                RoommateCalendarMember.of(allDayCalendar, secondUserId)
        ));

        RepeatRoommateCalendar repeatCal = repeatRoommateCalendarRepository.save(weeklyRepeat(calendar));
        excludeRoommateCalendarRepository.save(excludeNextWeek(repeatCal));

        return new SeedDataEvents.MatchIds(matchingReq.getId(), calendar.getId());
    }

    public List<SeedDataEvents.MatchIds> createLoadMatches(List<Long> memberIds, Long supportMemberId, List<SeedDataEvents.ChatIds> chats) {

        int recordCount = memberIds.size();

        List<RoommateMatchingRequired> matchingRequirements = new ArrayList<>(recordCount);
        List<MyRoommate> roommates = new ArrayList<>(recordCount);
        List<RoommateScore> roommateScores = new ArrayList<>(recordCount);
        List<RoommateHouseRule> houseRules = new ArrayList<>(recordCount);
        List<RoommateCalendarCategory> calendarCategories = new ArrayList<>(recordCount);
        List<RoommateCalendar> calendars = new ArrayList<>(recordCount);
        List<RoommateCalendarMember> calendarMembers = new ArrayList<>(recordCount * 2);
        List<RepeatRoommateCalendar> repeatingCalendars = new ArrayList<>(recordCount);
        List<ExcludeRoommateCalendar> excludedCalendarOccurrences = new ArrayList<>(recordCount);

        LocalDateTime startDate = calendarStart();
        for (int i = 0; i < recordCount; i++) {
            Long memberId = memberIds.get(i);
            RoommateMatchingRequired matching = RoommateMatchingRequired.builder()
                    .requesterId(memberId).requesteeId(supportMemberId).chattingRoomId(chats.get(i).roomId())
                    .status(RoommateRequiredStatus.ACCEPTED).build();
            matchingRequirements.add(matching);
            MyRoommate roommate = MyRoommate.builder().roommateMatchingRequired(matching).isDeleted(false).build();
            roommates.add(roommate);

            houseRules.add(RoommateHouseRule.builder().memberId(memberId).myRoommate(roommate)
                    .title("부하 테스트 생활 규칙 " + (i + 1)).contents("공용 공간을 깨끗하게 사용합니다.")
                    .isDeleted(false).build());

            RoommateCalendarCategory category = RoommateCalendarCategory.builder().name("부하 테스트 일정 " + (i + 1)).build();
            calendarCategories.add(category);
            RoommateCalendar calendar = RoommateCalendar.builder().myRoommate(roommate).memberId(memberId)
                    .roommateCalendarCategory(category).title("부하 테스트 일정 " + (i + 1))
                    .contents("nGrinder 일정 조회 테스트 데이터입니다.")
                    .startDate(startDate).endDate(startDate.plusHours(1))
                    .isAllDay(false).build();
            calendars.add(calendar);
            calendarMembers.add(RoommateCalendarMember.of(calendar, memberId));
            calendarMembers.add(RoommateCalendarMember.of(calendar, supportMemberId));
            RepeatRoommateCalendar repeat = weeklyRepeat(calendar);
            repeatingCalendars.add(repeat);
            excludedCalendarOccurrences.add(excludeNextWeek(repeat));
        }

        roommateMatchingRequiredRepository.saveAll(matchingRequirements);
        myRoommateRepository.saveAll(roommates);
        for (int i = 0; i < roommates.size(); i++) {
            roommateScores.add(RoommateScore.builder().myRoommate(roommates.get(i))
                    .chattingScoreId(chats.get(i).scoreId()).build());
        }
        roommateScoreRepository.saveAll(roommateScores);
        roommateHouseRuleRepository.saveAll(houseRules);
        roommateCalendarCategoryRepository.saveAll(calendarCategories);
        roommateCalendarRepository.saveAll(calendars);
        roommateCalendarMemberRepository.saveAll(calendarMembers);
        repeatRoommateCalendarRepository.saveAll(repeatingCalendars);
        excludeRoommateCalendarRepository.saveAll(excludedCalendarOccurrences);

        List<SeedDataEvents.MatchIds> matchIds = new ArrayList<>(recordCount);
        for (int i = 0; i < recordCount; i++) {
            matchIds.add(new SeedDataEvents.MatchIds(matchingRequirements.get(i).getId(), calendars.get(i).getId()));
        }

        return List.copyOf(matchIds);
    }

    private static LocalDateTime calendarStart() {
        return LocalDateTime.now(ZoneId.of("Asia/Seoul")).withNano(0);
    }

    private static RepeatRoommateCalendar weeklyRepeat(RoommateCalendar calendar) {
        return RepeatRoommateCalendar.builder()
                .roommateCalendar(calendar)
                .repeatType(RepeatType.WEEKLY)
                .endDate(calendar.getStartDate().plusMonths(3))
                .build();
    }

    private static ExcludeRoommateCalendar excludeNextWeek(RepeatRoommateCalendar repeat) {
        return ExcludeRoommateCalendar.builder()
                .repeatRoommateCalendar(repeat)
                .excludeAt(repeat.getRoommateCalendar().getStartDate().plusWeeks(1))
                .build();
    }
}
