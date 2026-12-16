package org.example.knockin.member.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.repository.BasicInformationRepository;
import org.example.knockin.member.repository.MemberProfileQueryRepository;
import org.example.knockin.member.repository.row.MemberBoardProfileRow;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberProfileQueryService {
    private final MemberProfileQueryRepository memberProfileQueryRepository;
    private final BasicInformationRepository basicInformationRepository;

    public List<Long> findBoardEligibleMemberIds(Long requesterId, Gender gender) {
        return memberProfileQueryRepository.findBoardEligibleMemberIds(requesterId, gender);
    }

    public List<MemberBoardProfileRow> findBoardProfiles(List<Long> memberIds) {
        return memberProfileQueryRepository.findBoardProfiles(memberIds);
    }

    public List<BoMemberListDto.Response.MemberInfo> findBackOfficeMemberRows(
            Pageable pageable, BoMemberListDto.Request request, List<Long> memberIds) {
        return memberProfileQueryRepository.findBackOfficeMemberRows(pageable, request, memberIds);
    }

    public Optional<BoMemberDetailDto.Response> findBackOfficeMemberDetail(Long memberId) {
        return memberProfileQueryRepository.findBackOfficeMemberDetail(memberId);
    }

    public List<Long> findMemberIdsByNameContaining(String name) {
        return basicInformationRepository.findMemberIdsByNameContaining(name);
    }
}
