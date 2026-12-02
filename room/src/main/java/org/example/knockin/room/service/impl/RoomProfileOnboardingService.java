package org.example.knockin.room.service.impl;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.OnBoardErrorCode;
import org.example.knockin.meta.event.RegionExistsQueryEvent;
import org.example.knockin.meta.event.OnboardingRegionIdsQueryEvent;
import org.example.knockin.room.dto.ModifyProfileRoomInfoDto;
import org.example.knockin.room.dto.SaveProfileRoomInfoDto;
import org.example.knockin.room.entity.OfferRoomType;
import org.example.knockin.room.entity.RoomOfferProfile;
import org.example.knockin.room.entity.RoomProfile;
import org.example.knockin.room.entity.RoomProfileType;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.room.entity.RoomSeekerProfileRegion;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.entity.SeekerRoomType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoomProfileOnboardingService {
    private final RoomProfileServiceImpl roomProfileService;
    private final RoomTypeServiceImpl roomTypeService;
    private final RoomSeekerProfileRegionServiceImpl roomSeekerProfileRegionService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(propagation = Propagation.MANDATORY)
    public RoomProfile saveRoomInfo(SaveProfileRoomInfoDto.Request request, Long memberId) {
        List<RoomProfile> existing = roomProfileService.findByMemberId(memberId);
        if (!existing.isEmpty()) {
            ModifyProfileRoomInfoDto.Request modifyRequest = ModifyProfileRoomInfoDto.Request.builder()
                    .type(request.getType())
                    .minDeposit(request.getMinDeposit())
                    .maxDeposit(request.getMaxDeposit())
                    .minMounthRent(request.getMinMounthRent())
                    .maxMounthRent(request.getMaxMounthRent())
                    .comeEnableAt(request.getComeEnableAt())
                    .region(request.getRegion())
                    .roomProfile(request.getRoomProfile())
                    .deposit(request.getDeposit())
                    .mounthRent(request.getMounthRent())
                    .isComeableAtNegotiable(request.isComeableAtNegotiable())
                    .build();
            modifyRoomInfo(modifyRequest, memberId);
            return roomProfileService.findByMemberId(memberId).getFirst();
        }
        RoomProfile roomProfile = null;

        switch (request.getType()) {
            case OFFER -> {
                List<OfferRoomType> offerRoomTypeList = new ArrayList<>();

                Long regionId = new RegionExistsQueryEvent(request.getRegion().getFirst()).publish(eventPublisher);
                RoomOfferProfile roomOfferProfile = roomProfileService.save(RoomOfferProfile.builder()
                        .memberId(memberId)
                        .regionId(regionId)
                        .deposit(request.getDeposit())
                        .monthlyRent(request.getMounthRent())
                        .isComeableAtNegotiable(request.isComeableAtNegotiable())
                        .comeableAt(request.getComeEnableAt()).build());
                roomProfile = roomOfferProfile;

                roomTypeService.findByRoomTypes(request.getRoomProfile()).forEach(item -> {
                    offerRoomTypeList.add(OfferRoomType.builder().roomType(item).roomOfferProfile(roomOfferProfile).build());
                });
                roomTypeService.saveOfferRoomTypeAll(offerRoomTypeList);
            }
            case SEEKER -> {
                List<SeekerRoomType> seekerRoomTypes = new ArrayList<>();
                List<RoomSeekerProfileRegion> roomSeekerProfileRegionList = new ArrayList<>();

                RoomSeekerProfile roomSeekerProfile = roomProfileService.save(RoomSeekerProfile.builder()
                        .memberId(memberId)
                        .minDeposit(request.getMinDeposit())
                        .maxDeposit(request.getMaxDeposit())
                        .minMonthlyRent(request.getMinMounthRent())
                        .maxMonthlyRent(request.getMaxMounthRent())
                        .isComeableAtNegotiable(request.isComeableAtNegotiable())
                        .comeableAt(request.getComeEnableAt()).build());
                roomProfile = roomSeekerProfile;

                new OnboardingRegionIdsQueryEvent(request.getRegion()).publish(eventPublisher).forEach(regionId -> {
                    roomSeekerProfileRegionList.add(
                            RoomSeekerProfileRegion.builder().roomSeekerProfile(roomSeekerProfile).regionId(regionId).build());
                });
                roomSeekerProfileRegionService.saveAll(roomSeekerProfileRegionList);

                roomTypeService.findByRoomTypes(request.getRoomProfile()).forEach(item -> {
                    seekerRoomTypes.add(SeekerRoomType.builder().roomType(item).roomSeekerProfile(roomSeekerProfile).build());
                });
                roomTypeService.saveSeekerRoomTypeAll(seekerRoomTypes);
            }
        }

        return roomProfile;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void modifyRoomInfo(ModifyProfileRoomInfoDto.Request request, Long memberId) {
        RoomProfile roomProfile = roomProfileService.findByMemberId(memberId).getFirst();
        RoomProfileType targetType = request.getType();

        if (roomProfile.getType() != targetType) {
            if (roomProfile instanceof RoomOfferProfile roomOfferProfile) {
                roomTypeService.deleteByRoomOfferProfile(roomOfferProfile);
            } else if (roomProfile instanceof RoomSeekerProfile seekerProfile) {
                roomTypeService.deleteByRoomSeekerProfile(seekerProfile);
                roomSeekerProfileRegionService.deleteByRoomSeekerProfile(seekerProfile);
            }

            roomProfileService.delete(roomProfile);

            if (targetType == RoomProfileType.SEEKER) {
                RoomSeekerProfile newSeekerProfile = roomProfileService.save(RoomSeekerProfile.builder()
                        .memberId(memberId)
                        .minDeposit(request.getMinDeposit())
                        .maxDeposit(request.getMaxDeposit())
                        .minMonthlyRent(request.getMinMounthRent())
                        .maxMonthlyRent(request.getMaxMounthRent())
                        .isComeableAtNegotiable(request.isComeableAtNegotiable())
                        .comeableAt(request.getComeEnableAt())
                        .build());

                List<RoomSeekerProfileRegion> seekerRegions = new OnboardingRegionIdsQueryEvent(request.getRegion()).publish(eventPublisher).stream().map(regionId -> RoomSeekerProfileRegion.builder().roomSeekerProfile(newSeekerProfile).regionId(regionId).build()).toList();
                roomSeekerProfileRegionService.saveAll(seekerRegions);

                List<SeekerRoomType> seekerRoomTypes = roomTypeService.findByRoomTypes(request.getRoomProfile()).stream().map(roomType -> SeekerRoomType.builder().roomSeekerProfile(newSeekerProfile).roomType(roomType).build()).toList();
                roomTypeService.saveSeekerRoomTypeAll(seekerRoomTypes);
            } else if (targetType == RoomProfileType.OFFER) {
                Long regionId = new RegionExistsQueryEvent(request.getRegion().getFirst()).publish(eventPublisher);

                RoomOfferProfile newOfferProfile = roomProfileService.save(RoomOfferProfile.builder()
                        .memberId(memberId)
                        .regionId(regionId)
                        .deposit(request.getDeposit())
                        .monthlyRent(request.getMounthRent())
                        .isComeableAtNegotiable(request.isComeableAtNegotiable())
                        .comeableAt(request.getComeEnableAt())
                        .build());

                List<OfferRoomType> offerRoomTypes = roomTypeService.findByRoomTypes(request.getRoomProfile()).stream().map(roomType -> OfferRoomType.builder().roomOfferProfile(newOfferProfile).roomType(roomType).build()).toList();
                roomTypeService.saveOfferRoomTypeAll(offerRoomTypes);
            }
        } else {
            List<RoomType> roomTypeList = roomTypeService.findByRoomTypes(request.getRoomProfile());

            if (roomProfile instanceof RoomOfferProfile roomOfferProfile) {
                Long regionId = new RegionExistsQueryEvent(request.getRegion().getFirst()).publish(eventPublisher);

                roomOfferProfile.updateOffer(request, regionId);
                roomTypeService.deleteByRoomOfferProfile(roomOfferProfile);

                List<OfferRoomType> offerRoomTypeList = roomTypeList.stream().map(item -> OfferRoomType.builder().roomType(item).roomOfferProfile(roomOfferProfile).build()).toList();
                roomTypeService.saveOfferRoomTypeAll(offerRoomTypeList);
            } else if (roomProfile instanceof RoomSeekerProfile seekerProfile) {
                List<Long> regionIds = new OnboardingRegionIdsQueryEvent(request.getRegion()).publish(eventPublisher);

                seekerProfile.updateSeeker(request);
                roomTypeService.deleteByRoomSeekerProfile(seekerProfile);

                List<SeekerRoomType> seekerRoomTypes = roomTypeList.stream().map(item -> SeekerRoomType.builder().roomType(item).roomSeekerProfile(seekerProfile).build()).toList();
                roomTypeService.saveSeekerRoomTypeAll(seekerRoomTypes);

                roomSeekerProfileRegionService.deleteByRoomSeekerProfile(seekerProfile);

                List<RoomSeekerProfileRegion> roomSeekerProfileRegionList = regionIds.stream().map(regionId -> RoomSeekerProfileRegion.builder().roomSeekerProfile(seekerProfile).regionId(regionId).build()).toList();
                roomSeekerProfileRegionService.saveAll(roomSeekerProfileRegionList);
            } else {
                throw new BusinessException(OnBoardErrorCode.ONBOARD_ROOM_INFO_VAILDATION_FAIL);
            }
        }
    }
}
