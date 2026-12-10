package org.example.knockin.life.repository;

import java.util.List;
import org.example.knockin.life.entity.MemberLifePatternLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberLifePatternLogRepository extends JpaRepository<MemberLifePatternLog, Long>, MemberLifePatternLogRepositoryCustom {
    @org.springframework.data.jpa.repository.Query("select distinct log.memberLifePatternLogDegree.id from MemberLifePatternLog log where log.memberId = :memberId")
    List<Long> findDegreeIdsByMemberId(@org.springframework.data.repository.query.Param("memberId") Long memberId);

    List<MemberLifePatternLog> findByMemberId(Long memberId);
}