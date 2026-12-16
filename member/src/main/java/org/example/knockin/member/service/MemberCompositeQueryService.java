package org.example.knockin.member.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.life.dto.MyPreferencesAllDto;
import org.example.knockin.life.dto.MyProfileAllDto;
import org.example.knockin.life.event.MatchingLifestylesQueryEvent;
import org.example.knockin.life.event.MatchingPreferencesQueryEvent;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.event.MemberCompositeQueryEvent;
import org.example.knockin.member.repository.MemberCompositeQueryRepository;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.MemberCompositeCandidateRow;
import org.example.knockin.member.repository.row.MemberCompositeLoginRow;
import org.example.knockin.member.repository.row.MemberCompositeProfileRow;
import org.example.knockin.mate.event.MemberHasRoommateQueryEvent;
import org.example.knockin.mate.event.RoommateMemberIdsQueryEvent;
import org.example.knockin.meta.dto.AuthResponse;
import org.example.knockin.meta.event.FileSavedNamesQueryEvent;
import org.example.knockin.meta.event.RegionFullNameQueryEvent;
import org.example.knockin.room.entity.RoomProfileType;
import org.example.knockin.room.event.MemberRoomProfileQueryEvent;
import org.example.knockin.room.event.RoomProfileIdsQueryEvent;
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
        Optional<MemberCompositeLoginRow> base = repository.findLoginBase(memberId);
        if (base.isEmpty()) {
            return Optional.empty();
        }
        MemberCompositeLoginRow row = base.orElseThrow();
        List<MatchingLifestyleRow> lifestyles = new MatchingLifestylesQueryEvent(List.of(memberId)).publish(eventPublisher);
        Optional<MemberRoomProfileQueryEvent.Details> room = new MemberRoomProfileQueryEvent(memberId).publish(eventPublisher);
        MatchingPreferencesQueryEvent.Details preferences = new MatchingPreferencesQueryEvent(List.of(memberId)).publish(eventPublisher);
        boolean hasRoommate = new MemberHasRoommateQueryEvent(memberId).publish(eventPublisher);
        AuthResponse.DeleteInfo deleteInfo = new AuthResponse.DeleteInfo();
        deleteInfo.setDelete(row.deleted() || !row.active());
        deleteInfo.setReason(row.deleted() ? "탈퇴한 회원입니다." : row.rejectReason());
        return Optional.of(AuthResponse.builder()
                .name(row.name())
                .basicInfo(row.basicInformationExists() && !lifestyles.isEmpty() && room.isPresent())
                .preferenceInfo(!preferences.conditions().isEmpty() && !preferences.weights().isEmpty())
                .deleteInfo(deleteInfo)
                .roommateInfo(hasRoommate)
                .build());
    }

    public MyProfileAllDto.Response.UserInfo findProfileInfo(Long memberId) {
        MemberCompositeProfileRow row = repository.findProfileInfo(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        MyProfileAllDto.Response.UserInfo userInfo = new MyProfileAllDto.Response.UserInfo();
        userInfo.setGender(row.gender());
        userInfo.setName(row.name());
        userInfo.setEmail(row.email());
        userInfo.setBirth(row.birth());
        userInfo.setMemberPrivacyType(row.privacyType());
        if (row.imageFileId() != null) {
            userInfo.setProfile(resolveFileNames(List.of(row.imageFileId()), true).get(row.imageFileId()));
        }
        if (row.birth() != null) {
            userInfo.setAge(Period.between(row.birth(), LocalDate.now()).getYears());
        }
        return userInfo;
    }

    public MyProfileAllDto.Response findProfile(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        List<MatchingLifestyleRow> lifestyleRows = new MatchingLifestylesQueryEvent(List.of(memberId)).publish(eventPublisher);
        List<MyProfileAllDto.Response.Lifestyle> lifestyles = lifestyleRows.stream()
                .map(this::toProfileLifestyle).toList();
        Optional<MemberRoomProfileQueryEvent.Details> room = new MemberRoomProfileQueryEvent(memberId).publish(eventPublisher);
        List<MyProfileAllDto.Response.Region> regions = new ArrayList<>();
        List<MyProfileAllDto.Response.RoomProfile> roomTypes = new ArrayList<>();
        RoomProfileType type = null;
        Integer deposit = null;
        Integer monthlyRent = null;
        Integer minDeposit = null;
        Integer maxDeposit = null;
        Integer minMonthlyRent = null;
        Integer maxMonthlyRent = null;
        java.time.LocalDateTime comeEnableAt = null;
        if (room.isPresent()) {
            MemberRoomProfileQueryEvent.Details details = room.orElseThrow();
            type = details.type();
            comeEnableAt = details.comeEnableAt();
            deposit = details.deposit();
            monthlyRent = details.monthlyRent();
            minDeposit = details.minDeposit();
            maxDeposit = details.maxDeposit();
            minMonthlyRent = details.minMonthlyRent();
            maxMonthlyRent = details.maxMonthlyRent();
            for (MemberRoomProfileQueryEvent.RoomTypeInfo roomType : details.roomTypes()) {
                MyProfileAllDto.Response.RoomProfile info = new MyProfileAllDto.Response.RoomProfile();
                info.setRoomProfileId(roomType.id());
                info.setRoomProfileName(roomType.name());
                roomTypes.add(info);
            }
            for (MemberRoomProfileQueryEvent.RegionInfo region : details.regions()) {
                regions.add(new MyProfileAllDto.Response.Region(region.id(), region.fullName()));
            }
            if (details.regionId() != null) {
                String regionName = new RegionFullNameQueryEvent(details.regionId()).publish(eventPublisher).orElse("");
                regions.add(new MyProfileAllDto.Response.Region(details.regionId(), regionName));
            }
        }
        return MyProfileAllDto.Response.builder()
                .lifestyles(lifestyles).type(type).comeEnableAt(comeEnableAt)
                .deposit(deposit).mounthRent(monthlyRent)
                .minDeposit(minDeposit).maxDeposit(maxDeposit)
                .minMounthRent(minMonthlyRent).maxMounthRent(maxMonthlyRent)
                .region(regions).roomProfile(roomTypes).userInfo(findProfileInfo(member.getId())).build();
    }

    public MyPreferencesAllDto.Response findPreferences(Long memberId) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        MatchingPreferencesQueryEvent.Details details = new MatchingPreferencesQueryEvent(List.of(memberId)).publish(eventPublisher);
        List<MyPreferencesAllDto.Response.Lifestyle> lifestyles = details.conditions().stream()
                .map(this::toPreferenceLifestyle).toList();
        List<MyPreferencesAllDto.Response.Condition> conditions = details.weights().stream()
                .map(this::toPreferenceCondition).toList();
        return MyPreferencesAllDto.Response.builder().lifestyles(lifestyles).conditions(conditions).build();
    }

    public List<MatchingBasicInfoRow> findMatchingCandidates(
            List<Long> excludedMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        if (limit <= 0) {
            return List.of();
        }
        MatchingCandidateSelection selection = selectMatchingCandidates(
                excludedMemberIds, limit, likedByMemberId, requesterId);
        List<Long> selectedMemberIds = selection.memberIds();
        if (selectedMemberIds.isEmpty()) {
            return List.of();
        }
        List<MemberCompositeCandidateRow> candidates = repository.findMatchingCandidates(
                selectedMemberIds, excludedMemberIds, likedByMemberId, requesterId);
        Map<Long, MemberCompositeCandidateRow> candidatesById = candidates.stream()
                .collect(java.util.stream.Collectors.toMap(
                        MemberCompositeCandidateRow::memberId, candidate -> candidate, (first, second) -> first));
        List<MemberCompositeCandidateRow> orderedCandidates = selectedMemberIds.stream()
                .map(candidatesById::get)
                .filter(java.util.Objects::nonNull)
                .toList();
        List<Long> memberIds = orderedCandidates.stream().map(MemberCompositeCandidateRow::memberId).toList();
        List<Long> roommateMemberIds = memberIds.isEmpty() ? List.of()
                : new RoommateMemberIdsQueryEvent(memberIds).publish(eventPublisher);
        Map<Long, String> imageNames = resolveCandidateImages(orderedCandidates);
        List<MatchingBasicInfoRow> result = new ArrayList<>();
        for (MemberCompositeCandidateRow candidate : orderedCandidates) {
            RoomProfileIdsQueryEvent.ProfileInfo profile = selection.profiles().get(candidate.memberId());
            if (profile == null) {
                continue;
            }
            result.add(new MatchingBasicInfoRow(candidate.memberId(), candidate.imageFileId() == null ? null : imageNames.get(candidate.imageFileId()),
                    candidate.name(), candidate.birth(), candidate.gender(), profile.roomProfileId(),
                    profile.type(), roommateMemberIds.contains(candidate.memberId())));
        }
        return List.copyOf(result);
    }

    private MatchingCandidateSelection selectMatchingCandidates(
            List<Long> excludedMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        List<Long> selectedMemberIds = new ArrayList<>();
        Map<Long, RoomProfileIdsQueryEvent.ProfileInfo> selectedProfiles = new HashMap<>();
        Set<Long> visitedMemberIds = new LinkedHashSet<>();
        if (excludedMemberIds != null) {
            visitedMemberIds.addAll(excludedMemberIds);
        }
        while (selectedMemberIds.size() < limit) {
            int remaining = limit - selectedMemberIds.size();
            List<Long> candidateIdBatch = repository.findMatchingCandidateIds(
                    new ArrayList<>(visitedMemberIds), likedByMemberId, requesterId, remaining);
            if (candidateIdBatch.isEmpty()) {
                break;
            }
            Map<Long, RoomProfileIdsQueryEvent.ProfileInfo> profileBatch =
                    new RoomProfileIdsQueryEvent(candidateIdBatch).publish(eventPublisher);
            for (Long candidateId : candidateIdBatch) {
                RoomProfileIdsQueryEvent.ProfileInfo profile = profileBatch.get(candidateId);
                if (profile == null) {
                    continue;
                }
                selectedMemberIds.add(candidateId);
                selectedProfiles.put(candidateId, profile);
            }

            if (candidateIdBatch.size() < remaining) {
                break;
            }
            visitedMemberIds.addAll(candidateIdBatch);
        }
        return new MatchingCandidateSelection(List.copyOf(selectedMemberIds), Map.copyOf(selectedProfiles));
    }

    private record MatchingCandidateSelection(
            List<Long> memberIds, Map<Long, RoomProfileIdsQueryEvent.ProfileInfo> profiles) {
    }

    public List<MatchingBasicInfoRow> findMatchingBasicRow(
            List<Long> excludedMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        return findMatchingCandidates(excludedMemberIds, limit, likedByMemberId, requesterId);
    }

    public Optional<MatchingBasicInfoRow> findMatchingCandidate(Long memberId) {
        Optional<MemberCompositeCandidateRow> candidate = repository.findMatchingCandidate(memberId);
        if (candidate.isEmpty()) {
            return Optional.empty();
        }
        MemberCompositeCandidateRow row = candidate.orElseThrow();
        RoomProfileIdsQueryEvent.ProfileInfo profile = new RoomProfileIdsQueryEvent(List.of(memberId))
                .publish(eventPublisher).get(memberId);
        if (profile == null) {
            return Optional.empty();
        }
        boolean matched = new MemberHasRoommateQueryEvent(memberId).publish(eventPublisher);
        Map<Long, String> imageNames = resolveCandidateImages(List.of(row));
        String image = row.imageFileId() == null ? null : imageNames.get(row.imageFileId());
        return Optional.of(new MatchingBasicInfoRow(memberId, image, row.name(), row.birth(), row.gender(),
                profile.roomProfileId(), profile.type(), matched));
    }

    public Optional<MatchingBasicInfoRow> findMatchingBasicRowById(Long memberId) {
        return findMatchingCandidate(memberId);
    }

    public Optional<ChattingRoomBasicInfoRow> findChatProfile(Long memberId) {
        return findChatProfiles(List.of(memberId)).stream().findFirst();
    }

    public List<ChattingRoomBasicInfoRow> findChatProfiles(List<Long> memberIds) {
        List<MemberCompositeCandidateRow> rows = repository.findChatProfiles(memberIds);
        Map<Long, String> imageNames = resolveCandidateImages(rows, true);
        return rows.stream().map(row -> new ChattingRoomBasicInfoRow(row.memberId(), row.name(),
                row.birth(), row.gender(), row.imageFileId() == null ? null : imageNames.get(row.imageFileId()))).toList();
    }

    private MyProfileAllDto.Response.Lifestyle toProfileLifestyle(MatchingLifestyleRow row) {
        MyProfileAllDto.Response.Lifestyle lifestyle = new MyProfileAllDto.Response.Lifestyle();
        lifestyle.setId(row.lifestyleId());
        lifestyle.setLifestyleId(row.lifePatternId());
        lifestyle.setName(row.name());
        lifestyle.setValue(row.value());
        lifestyle.setDescription(row.description());
        lifestyle.setType(row.type());
        return lifestyle;
    }

    private MyPreferencesAllDto.Response.Lifestyle toPreferenceLifestyle(MatchingPreferenceConditionRow row) {
        MyPreferencesAllDto.Response.Lifestyle lifestyle = new MyPreferencesAllDto.Response.Lifestyle();
        lifestyle.setId(row.conditionId());
        lifestyle.setLifestyleId(row.lifePatternId());
        lifestyle.setName(row.name());
        lifestyle.setValue(row.value());
        lifestyle.setDescription(row.description());
        lifestyle.setType(row.type());
        return lifestyle;
    }

    private MyPreferencesAllDto.Response.Condition toPreferenceCondition(MatchingPreferenceConditionWeightRow row) {
        MyPreferencesAllDto.Response.Condition condition = new MyPreferencesAllDto.Response.Condition();
        condition.setConditionsId(row.lifePatternId());
        condition.setName(row.name());
        return condition;
    }

    private Map<Long, String> resolveCandidateImages(List<MemberCompositeCandidateRow> rows) {
        return resolveCandidateImages(rows, false);
    }

    private Map<Long, String> resolveCandidateImages(List<MemberCompositeCandidateRow> rows, boolean includeDeleted) {
        List<Long> fileIds = rows.stream().map(MemberCompositeCandidateRow::imageFileId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        return resolveFileNames(fileIds, includeDeleted);
    }

    private Map<Long, String> resolveFileNames(List<Long> fileIds) {
        return resolveFileNames(fileIds, false);
    }

    private Map<Long, String> resolveFileNames(List<Long> fileIds, boolean includeDeleted) {
        return fileIds.isEmpty() ? Map.of()
                : new FileSavedNamesQueryEvent(fileIds, includeDeleted).publish(eventPublisher);
    }
}
