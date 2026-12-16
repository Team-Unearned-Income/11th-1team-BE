package org.example.knockin.room.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.entity.RoomOfferProfile;
import org.example.knockin.room.entity.RoomProfile;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.room.event.MemberRoomProfileQueryEvent;
import org.example.knockin.room.event.RoomProfileIdsQueryEvent;
import org.example.knockin.room.repository.OfferRoomTypeRepository;
import org.example.knockin.room.repository.RoomProfileRepository;
import org.example.knockin.room.repository.RoomSeekerProfileRegionRepository;
import org.example.knockin.room.repository.SeekerRoomTypeRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberRoomProfileQueryService {
    private final RoomProfileRepository roomProfileRepository;
    private final OfferRoomTypeRepository offerRoomTypeRepository;
    private final SeekerRoomTypeRepository seekerRoomTypeRepository;
    private final RoomSeekerProfileRegionRepository roomSeekerProfileRegionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Map<Long, RoomProfileIdsQueryEvent.ProfileInfo> findProfileIds(List<Long> memberIds) {
        return roomProfileRepository.findByMemberIdIn(memberIds).stream()
                .collect(Collectors.toMap(RoomProfile::getMemberId,
                        profile -> new RoomProfileIdsQueryEvent.ProfileInfo(profile.getId(), profile.getType()),
                        (first, second) -> second));
    }

    public Optional<MemberRoomProfileQueryEvent.Details> findByMemberId(Long memberId) {
        List<RoomProfile> profiles = roomProfileRepository.findByMemberId(memberId);
        if (profiles.isEmpty()) {
            return Optional.empty();
        }

        RoomProfile profile = profiles.stream()
                .max(java.util.Comparator.comparing(RoomProfile::getCreatedAt))
                .orElseThrow();
        if (profile instanceof RoomOfferProfile offer) {
            List<MemberRoomProfileQueryEvent.RoomTypeInfo> roomTypes = offerRoomTypeRepository
                    .findAllByRoomOfferProfile(offer).stream()
                    .map(link -> new MemberRoomProfileQueryEvent.RoomTypeInfo(
                            link.getRoomType().getId(), link.getRoomType().getName()))
                    .toList();
            return Optional.of(new MemberRoomProfileQueryEvent.Details(
                    profile.getType(), profile.getComeableAt(), offer.getDeposit(), offer.getMonthlyRent(),
                    null, null, null, null, offer.getRegionId(), roomTypes, List.of()));
        }

        RoomSeekerProfile seeker = (RoomSeekerProfile) profile;
        List<MemberRoomProfileQueryEvent.RoomTypeInfo> roomTypes = seekerRoomTypeRepository
                .findAllByRoomSeekerProfile(seeker).stream()
                .map(link -> new MemberRoomProfileQueryEvent.RoomTypeInfo(
                        link.getRoomType().getId(), link.getRoomType().getName()))
                .toList();
        List<Long> regionIds = roomSeekerProfileRegionRepository.findAllByRoomSeekerProfile(seeker).stream()
                .map(link -> link.getRegionId()).toList();
        Map<Long, RegionHierarchyQueryEvent.Info> regionHierarchy = regionIds.isEmpty() ? Map.of()
                : new RegionHierarchyQueryEvent(regionIds).publish(eventPublisher);
        List<MemberRoomProfileQueryEvent.RegionInfo> regions = regionIds.stream()
                .map(regionId -> {
                    RegionHierarchyQueryEvent.Info info = regionHierarchy.get(regionId);
                    String fullName = info == null ? "" : java.util.stream.Stream.of(
                                    info.grandParentName(), info.parentName(), info.name())
                            .filter(name -> name != null && !name.isBlank())
                            .collect(java.util.stream.Collectors.joining(" "));
                    return new MemberRoomProfileQueryEvent.RegionInfo(regionId, fullName);
                })
                .toList();
        return Optional.of(new MemberRoomProfileQueryEvent.Details(
                profile.getType(), profile.getComeableAt(), null, null, seeker.getMinDeposit(),
                seeker.getMaxDeposit(), seeker.getMinMonthlyRent(), seeker.getMaxMonthlyRent(),
                null, roomTypes, regions));
    }
}
