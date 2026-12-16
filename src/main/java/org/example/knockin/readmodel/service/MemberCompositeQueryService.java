package org.example.knockin.readmodel.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.life.dto.MyPreferencesAllDto;
import org.example.knockin.life.dto.MyProfileAllDto;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.example.knockin.meta.dto.AuthResponse;
import org.example.knockin.meta.event.RegionFullNameQueryEvent;
import org.example.knockin.readmodel.repository.MemberCompositeQueryRepository;
import org.example.knockin.room.entity.RoomOfferProfile;
import org.example.knockin.room.entity.RoomProfile;
import org.example.knockin.room.entity.RoomProfileType;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberCompositeQueryService {
    private final MemberCompositeQueryRepository repository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Optional<AuthResponse> findLogin(Long memberId) {
        return repository.findMemberInfo(memberId);
    }

    public MyProfileAllDto.Response.UserInfo findProfileInfo(Long memberId) {
        return repository.findByProfile(requireMember(memberId));
    }

    public MyProfileAllDto.Response findProfile(Long memberId) {
        Member member = requireMember(memberId);
        MyProfileAllDto.Response.UserInfo userInfo = repository.findByProfile(member);
        if (userInfo.getBirth() != null) {
            userInfo.setAge(Period.between(userInfo.getBirth(), LocalDate.now()).getYears());
        }
        List<MyProfileAllDto.Response.Lifestyle> lifestyles = repository.findByLifePattern(member);
        List<MyProfileAllDto.Response.Region> regions = new ArrayList<>();
        List<MyProfileAllDto.Response.RoomProfile> roomProfiles = new ArrayList<>();
        RoomProfileType type = null;
        LocalDateTime comeEnableAt = null;
        Integer deposit = null;
        Integer mounthRent = null;
        Integer minDeposit = null;
        Integer maxDeposit = null;
        Integer minMounthRent = null;
        Integer maxMounthRent = null;

        RoomProfile roomProfileEntity = repository.findByRoomProfile(member).orElse(null);
        if (roomProfileEntity != null) {
            type = roomProfileEntity.getType();
            comeEnableAt = roomProfileEntity.getComeableAt();
            if (roomProfileEntity instanceof RoomOfferProfile offer) {
                deposit = offer.getDeposit();
                mounthRent = offer.getMonthlyRent();
                Long regionId = offer.getRegionId();
                if (regionId != null) {
                    MyProfileAllDto.Response.Region region = new MyProfileAllDto.Response.Region();
                    region.setRegionId(regionId);
                    region.setRegion(new RegionFullNameQueryEvent(regionId).publish(eventPublisher).orElse(""));
                    regions.add(region);
                }
                roomProfiles = repository.findRoomTypes(offer);
            } else if (roomProfileEntity instanceof RoomSeekerProfile seeker) {
                minDeposit = seeker.getMinDeposit();
                maxDeposit = seeker.getMaxDeposit();
                minMounthRent = seeker.getMinMonthlyRent();
                maxMounthRent = seeker.getMaxMonthlyRent();
                regions.addAll(repository.findRegionBySeeker(seeker));
                roomProfiles = repository.findRoomTypes(seeker);
            }
        }
        return MyProfileAllDto.Response.builder()
                .lifestyles(lifestyles).type(type).comeEnableAt(comeEnableAt)
                .deposit(deposit).mounthRent(mounthRent)
                .minDeposit(minDeposit).maxDeposit(maxDeposit)
                .minMounthRent(minMounthRent).maxMounthRent(maxMounthRent)
                .region(regions).roomProfile(roomProfiles).userInfo(userInfo).build();
    }

    public MyPreferencesAllDto.Response findPreferences(Long memberId) {
        Member member = requireMember(memberId);
        return MyPreferencesAllDto.Response.builder()
                .lifestyles(repository.findPreferenceLifeStyle(member))
                .conditions(repository.findPreferenceCondition(member)).build();
    }

    public List<MatchingBasicInfoRow> findMatchingCandidates(
            List<Long> excludeMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        return repository.findMatchingBasicRow(excludeMemberIds, limit, likedByMemberId, requesterId);
    }

    public Optional<MatchingBasicInfoRow> findMatchingCandidate(Long memberId) {
        return repository.findMatchingBasicRowById(memberId);
    }

    public Optional<ChattingRoomBasicInfoRow> findChatProfile(Long memberId) {
        return repository.findChatProfile(memberId);
    }

    public List<ChattingRoomBasicInfoRow> findChatProfiles(List<Long> memberIds) {
        return repository.findChatProfiles(memberIds);
    }

    private Member requireMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    }
}
