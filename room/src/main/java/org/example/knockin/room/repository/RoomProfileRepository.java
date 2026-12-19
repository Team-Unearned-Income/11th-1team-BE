package org.example.knockin.room.repository;

import org.example.knockin.room.entity.RoomProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Collection;

public interface RoomProfileRepository extends JpaRepository<RoomProfile, Long>, RoomProfileRepositoryCustom {
    List<RoomProfile> findByMemberId(Long memberId);
    List<RoomProfile> findByMemberIdIn(Collection<Long> memberIds);
}
