package org.example.knockin.mate.repository;

import org.example.knockin.mate.entity.MyRoommate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MyRoommateRepository extends JpaRepository<MyRoommate, Long>, MyRoommateRepositoryCustom {
    @org.springframework.data.jpa.repository.Query("select m.roommateMatchingRequired.chattingRoomId from MyRoommate m where m.isDeleted = false and m.roommateMatchingRequired.chattingRoomId in :chatRoomIds")
    java.util.List<Long> findActiveChatRoomIds(@org.springframework.data.repository.query.Param("chatRoomIds") java.util.List<Long> chatRoomIds);
}