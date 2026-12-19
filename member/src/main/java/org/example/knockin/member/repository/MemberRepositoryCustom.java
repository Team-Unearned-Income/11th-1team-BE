package org.example.knockin.member.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.verification.entity.LoginProviderType;

public interface MemberRepositoryCustom {
    Optional<Member> findMemberByProvider(String providerId, LoginProviderType providerType);

    Optional<Member> findByProviderId(String providerId);

    List<Long> findDeletionTargetIdsForUpdate(List<Long> memberIds, LocalDateTime thresholdDate);

    long deleteMembersByIds(List<Long> memberIds);

    List<MemberWithNameRow> findAllWithNameRowById(List<Long> ids);
}
