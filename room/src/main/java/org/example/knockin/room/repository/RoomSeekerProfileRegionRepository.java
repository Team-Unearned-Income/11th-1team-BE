package org.example.knockin.room.repository;

import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.room.entity.RoomSeekerProfileRegion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomSeekerProfileRegionRepository extends JpaRepository<RoomSeekerProfileRegion, Long> {
    java.util.List<RoomSeekerProfileRegion> findAllByRoomSeekerProfile(RoomSeekerProfile roomSeekerProfile);
    void deleteByRoomSeekerProfile(RoomSeekerProfile roomSeekerProfile);
}
