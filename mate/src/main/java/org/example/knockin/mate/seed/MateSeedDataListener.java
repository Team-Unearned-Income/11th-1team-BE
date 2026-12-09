package org.example.knockin.mate.seed;

import java.time.LocalDateTime;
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
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class MateSeedDataListener {

    private final MemberRepository memberRepository;
    private final RoommateMatchingRequiredRepository roommateMatchingRequiredRepository;
    private final MyRoommateRepository myRoommateRepository;
    private final RoommateHouseRuleRepository roommateHouseRuleRepository;
    private final RoommateCalendarCategoryRepository roommateCalendarCategoryRepository;
    private final RoommateCalendarRepository roommateCalendarRepository;
    private final RoommateCalendarMemberRepository roommateCalendarMemberRepository;
    private final RoommateScoreRepository roommateScoreRepository;
    private final RepeatRoommateCalendarRepository repeatRoommateCalendarRepository;
    private final ExcludeRoommateCalendarRepository excludeRoommateCalendarRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateMatches event) {
        var members = event.getMembers();
        var chat = event.getChat();

        Member user1 = memberRepository.getReferenceById(members.firstUserId());
        Member user2 = memberRepository.getReferenceById(members.secondUserId());

        RoommateMatchingRequired matchingReq = RoommateMatchingRequired.builder()
                .requester(user2)
                .requestee(user1)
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
                .memberId(user1.getId())
                .myRoommate(myRoommate)
                .title("청소 규칙")
                .contents("화장실 청소는 매주 토요일 교대로 진행합니다.")
                .isDeleted(false)
                .build();
        RoommateHouseRule rule2 = RoommateHouseRule.builder()
                .memberId(user1.getId())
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

        RoommateCalendar calendar = RoommateCalendar.builder()
                .myRoommate(myRoommate)
                .memberId(user1.getId())
                .roommateCalendarCategory(calCat)
                .title("거실 및 주방 청소")
                .contents("주말 맞이 대청소")
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusHours(2))
                .isDeleted(false)
                .build();
        roommateCalendarRepository.save(calendar);

        RoommateCalendarMember calMem1 = RoommateCalendarMember.of(calendar, user1.getId());
        RoommateCalendarMember calMem2 = RoommateCalendarMember.of(calendar, user2.getId());
        roommateCalendarMemberRepository.saveAll(List.of(calMem1, calMem2));

        RepeatRoommateCalendar repeatCal = repeatRoommateCalendarRepository.save(RepeatRoommateCalendar.builder()
                .roommateCalendar(calendar)
                .repeatType(RepeatType.WEEKLY)
                .endDate(LocalDateTime.now().plusMonths(3))
                .build());

        excludeRoommateCalendarRepository.save(ExcludeRoommateCalendar.builder()
                .repeatRoommateCalendar(repeatCal)
                .excludeAt(LocalDateTime.now().plusDays(7))
                .build());

        event.complete(new SeedDataEvents.MatchIds(matchingReq.getId(), calendar.getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMatches event) {
        var memberIds = event.getMemberIds();
        var supportMemberId = event.getSupportMemberId();
        var chats = event.getChats();

        int recordCount = memberIds.size();
        Member supportMember = memberRepository.getReferenceById(supportMemberId);

        List<RoommateMatchingRequired> matchingRequirements = new ArrayList<>(recordCount);
        List<MyRoommate> roommates = new ArrayList<>(recordCount);
        List<RoommateScore> roommateScores = new ArrayList<>(recordCount);
        List<RoommateHouseRule> houseRules = new ArrayList<>(recordCount);
        List<RoommateCalendarCategory> calendarCategories = new ArrayList<>(recordCount);
        List<RoommateCalendar> calendars = new ArrayList<>(recordCount);
        List<RoommateCalendarMember> calendarMembers = new ArrayList<>(recordCount * 2);
        List<RepeatRoommateCalendar> repeatingCalendars = new ArrayList<>(recordCount);
        List<ExcludeRoommateCalendar> excludedCalendarOccurrences = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            Member member = memberRepository.getReferenceById(memberIds.get(i));
            RoommateMatchingRequired matching = RoommateMatchingRequired.builder()
                    .requester(member).requestee(supportMember).chattingRoomId(chats.get(i).roomId())
                    .status(RoommateRequiredStatus.ACCEPTED).build();
            matchingRequirements.add(matching);
            MyRoommate roommate = MyRoommate.builder().roommateMatchingRequired(matching).isDeleted(false).build();
            roommates.add(roommate);

            houseRules.add(RoommateHouseRule.builder().memberId(member.getId()).myRoommate(roommate)
                    .title("부하 테스트 생활 규칙 " + (i + 1)).contents("공용 공간을 깨끗하게 사용합니다.")
                    .isDeleted(false).build());

            RoommateCalendarCategory category = RoommateCalendarCategory.builder().name("부하 테스트 일정 " + (i + 1)).build();
            calendarCategories.add(category);
            RoommateCalendar calendar = RoommateCalendar.builder().myRoommate(roommate).memberId(member.getId())
                    .roommateCalendarCategory(category).title("부하 테스트 일정 " + (i + 1))
                    .contents("nGrinder 일정 조회 테스트 데이터입니다.")
                    .startDate(LocalDateTime.now()).endDate(LocalDateTime.now().plusHours(1))
                    .isDeleted(false).build();
            calendars.add(calendar);
            calendarMembers.add(RoommateCalendarMember.of(calendar, member.getId()));
            calendarMembers.add(RoommateCalendarMember.of(calendar, supportMember.getId()));
            RepeatRoommateCalendar repeat = RepeatRoommateCalendar.builder().roommateCalendar(calendar)
                    .repeatType(RepeatType.WEEKLY).endDate(LocalDateTime.now().plusMonths(3)).build();
            repeatingCalendars.add(repeat);
            excludedCalendarOccurrences.add(ExcludeRoommateCalendar.builder().repeatRoommateCalendar(repeat)
                    .excludeAt(LocalDateTime.now().plusDays(7)).build());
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

        event.complete(List.copyOf(matchIds));
    }
}
