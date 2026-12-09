package org.example.knockin.room.seed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.room.entity.OfferRoomType;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.room.entity.RoomExtraOptionFile;
import org.example.knockin.room.entity.RoomOfferProfile;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.room.entity.RoomSeekerProfileRegion;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.entity.RoomTypeFile;
import org.example.knockin.room.entity.SeekerRoomType;
import org.example.knockin.room.repository.OfferRoomTypeRepository;
import org.example.knockin.room.repository.RoomExtraOptionFileRepository;
import org.example.knockin.room.repository.RoomExtraOptionRepository;
import org.example.knockin.room.repository.RoomOfferProfileRepository;
import org.example.knockin.room.repository.RoomSeekerProfileRegionRepository;
import org.example.knockin.room.repository.RoomSeekerProfileRepository;
import org.example.knockin.room.repository.RoomTypeFileRepository;
import org.example.knockin.room.repository.RoomTypeRepository;
import org.example.knockin.room.repository.SeekerRoomTypeRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class RoomSeedDataListener {

    private final RoomTypeRepository roomTypeRepository;
    private final RoomExtraOptionRepository roomExtraOptionRepository;
    private final RoomOfferProfileRepository roomOfferProfileRepository;
    private final RoomSeekerProfileRepository roomSeekerProfileRepository;
    private final OfferRoomTypeRepository offerRoomTypeRepository;
    private final SeekerRoomTypeRepository seekerRoomTypeRepository;
    private final RoomSeekerProfileRegionRepository roomSeekerProfileRegionRepository;
    private final RoomTypeFileRepository roomTypeFileRepository;
    private final RoomExtraOptionFileRepository roomExtraOptionFileRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateRoomTypes event) {
        var files = event.getFiles();

        RoomType oneRoom = RoomType.builder().name("원룸").isDeleted(false).build();
        RoomType twoRoom = RoomType.builder().name("투룸").isDeleted(false).build();
        RoomType threeRoomPlus = RoomType.builder().name("쓰리룸+").isDeleted(false).build();
        RoomType officetel = RoomType.builder().name("오피스텔").isDeleted(false).build();
        RoomType apartment = RoomType.builder().name("아파트").isDeleted(false).build();
        roomTypeRepository.saveAll(List.of(oneRoom, twoRoom, threeRoomPlus, officetel, apartment));

        RoomExtraOption fullOption = RoomExtraOption.builder().name("풀옵션").isDeleted(false).build();
        RoomExtraOption elevator = RoomExtraOption.builder().name("엘레베이터").isDeleted(false).build();
        RoomExtraOption parking = RoomExtraOption.builder().name("주차가능").isDeleted(false).build();
        RoomExtraOption veranda = RoomExtraOption.builder().name("베란다/발코니").isDeleted(false).build();
        RoomExtraOption petAvailable = RoomExtraOption.builder().name("반려동물 협의").isDeleted(false).build();
        RoomExtraOption securityCctv = RoomExtraOption.builder().name("보안/CCTV").isDeleted(false).build();

        roomExtraOptionRepository.saveAll(List.of(fullOption, elevator, parking, veranda, petAvailable, securityCctv));

        roomTypeFileRepository.save(RoomTypeFile.builder().roomType(oneRoom).fileId(files.roomTypeId()).build());
        roomExtraOptionFileRepository.save(RoomExtraOptionFile.builder().roomExtraOption(fullOption).fileId(files.roomOptionId()).build());

        event.complete(new SeedDataEvents.RoomIds(List.of(oneRoom.getId(), twoRoom.getId(), threeRoomPlus.getId(), officetel.getId(), apartment.getId()), fullOption.getId(), elevator.getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateRoomProfiles event) {
        var members = event.getMembers();
        var seoulId = event.getSeoulId();
        var roomTypeId = event.getRoomTypeId();

        RoomType oneRoom = roomTypeRepository.getReferenceById(roomTypeId);

        RoomOfferProfile offerProfile = RoomOfferProfile.builder()
                .memberId(members.firstUserId())
                .regionId(seoulId)
                .deposit(500)
                .monthlyRent(50)
                .comeableAt(LocalDateTime.now().plusDays(7))
                .isComeableAtNegotiable(true)
                .build();
        RoomSeekerProfile seekerProfile = RoomSeekerProfile.builder()
                .memberId(members.secondUserId())
                .minDeposit(100)
                .maxDeposit(1000)
                .minMonthlyRent(30)
                .maxMonthlyRent(80)
                .comeableAt(LocalDateTime.now().plusDays(7))
                .isComeableAtNegotiable(true)
                .build();
        roomOfferProfileRepository.save(offerProfile);
        roomSeekerProfileRepository.save(seekerProfile);

        offerRoomTypeRepository.save(OfferRoomType.builder().roomOfferProfile(offerProfile).roomType(oneRoom).build());
        seekerRoomTypeRepository.save(SeekerRoomType.builder().roomSeekerProfile(seekerProfile).roomType(oneRoom).build());
        roomSeekerProfileRegionRepository.save(RoomSeekerProfileRegion.builder().roomSeekerProfile(seekerProfile).regionId(seoulId).build());

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadRoomProfiles event) {
        var members = event.getMembers();
        var regionIds = event.getRegionIds();
        var roomTypeIds = event.getRoomTypeIds();

        int recordCount = members.memberIds().size();

        List<RoomOfferProfile> offerProfiles = new ArrayList<>(recordCount);
        List<RoomSeekerProfile> seekerProfiles = new ArrayList<>(recordCount);
        List<OfferRoomType> offerRoomTypes = new ArrayList<>(recordCount);
        List<SeekerRoomType> seekerRoomTypes = new ArrayList<>(recordCount);
        List<RoomSeekerProfileRegion> seekerProfileRegions = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            RoomType roomType = roomTypeRepository.getReferenceById(roomTypeIds.get(i % roomTypeIds.size()));
            Long regionId = regionIds.get(i % regionIds.size());
            RoomOfferProfile offerProfile = RoomOfferProfile.builder()
                    .memberId(members.memberIds().get(i)).regionId(regionId).deposit(300 + i % 20 * 50)
                    .monthlyRent(30 + i % 10 * 5).comeableAt(LocalDateTime.now().plusDays(i % 90 + 1))
                    .isComeableAtNegotiable(i % 2 == 0).build();
            offerProfiles.add(offerProfile);
            RoomSeekerProfile seekerProfile = RoomSeekerProfile.builder()
                    .memberId(members.seekerIds().get(i)).minDeposit(100).maxDeposit(1000).minMonthlyRent(30).maxMonthlyRent(80)
                    .comeableAt(LocalDateTime.now().plusDays(i % 90 + 1))
                    .isComeableAtNegotiable(i % 2 == 0).build();
            seekerProfiles.add(seekerProfile);
            offerRoomTypes.add(OfferRoomType.builder().roomOfferProfile(offerProfile).roomType(roomType).build());
            seekerRoomTypes.add(SeekerRoomType.builder().roomSeekerProfile(seekerProfile).roomType(roomType).build());
            seekerProfileRegions.add(RoomSeekerProfileRegion.builder().roomSeekerProfile(seekerProfile).regionId(regionId).build());

        }

        roomOfferProfileRepository.saveAll(offerProfiles);
        roomSeekerProfileRepository.saveAll(seekerProfiles);
        offerRoomTypeRepository.saveAll(offerRoomTypes);
        seekerRoomTypeRepository.saveAll(seekerRoomTypes);
        roomSeekerProfileRegionRepository.saveAll(seekerProfileRegions);

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadRoomTypes event) {
        var fileIds = event.getFileIds();

        int recordCount = fileIds.size();

        List<RoomType> roomTypes = new ArrayList<>(recordCount);
        List<RoomExtraOption> roomExtraOptions = new ArrayList<>(recordCount);

        for (int i = 1; i <= recordCount; i++) {
            roomTypes.add(RoomType.builder().name("부하테스트 방 유형 " + i).isDeleted(false).build());
            roomExtraOptions.add(RoomExtraOption.builder().name("부하테스트 옵션 " + i).isDeleted(false).build());
        }

        roomTypeRepository.saveAll(roomTypes);
        roomExtraOptionRepository.saveAll(roomExtraOptions);

        List<RoomTypeFile> roomTypeFiles = new ArrayList<>(recordCount);
        List<RoomExtraOptionFile> roomExtraOptionFiles = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            roomTypeFiles.add(RoomTypeFile.builder().roomType(roomTypes.get(i)).fileId(fileIds.get(i)).build());
            roomExtraOptionFiles.add(RoomExtraOptionFile.builder().roomExtraOption(roomExtraOptions.get(i)).fileId(fileIds.get(i)).build());
        }

        roomTypeFileRepository.saveAll(roomTypeFiles);
        roomExtraOptionFileRepository.saveAll(roomExtraOptionFiles);

        event.complete(true);
    }
}
