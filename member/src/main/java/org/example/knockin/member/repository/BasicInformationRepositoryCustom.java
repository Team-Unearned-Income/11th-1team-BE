package org.example.knockin.member.repository;

import java.util.List;
import java.util.Optional;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Member;

public interface BasicInformationRepositoryCustom {
    boolean isExsitBasicInformation(Member member);

    Optional<BasicInformation> findLatestBasicInformation(Long memberId);

    List<Long> findMemberIdsByNameContaining(String name);
}
