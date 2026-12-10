package org.example.knockin.declaration.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.entity.RoommateBoardDeclaration;
import org.example.knockin.declaration.dto.BoReportDoneListDto;
import org.example.knockin.declaration.dto.BoReportWaitListDto;
import org.example.knockin.declaration.service.DeclarationService;
import org.example.knockin.global.exception.RoommateBoardErrorCode;
import org.example.knockin.declaration.entity.MemberDeclaration;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.DeclarationErrorCode;
import org.example.knockin.declaration.entity.DeclarationType;
import org.example.knockin.global.util.ReportType;
import org.example.knockin.declaration.repository.RoommateBoardDeclarationRepository;
import org.example.knockin.declaration.repository.MemberDeclarationRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeclarationServiceImpl implements DeclarationService {
    private final MemberDeclarationRepository memberDeclarationRepository;
    private final RoommateBoardDeclarationRepository roommateBoardDeclarationRepository;

    @Override
    public List<BoReportWaitListDto.Response.ReportInfo> findReportWaitList(Pageable pageable) {
        List<BoReportWaitListDto.Response.ReportInfo> memberReports = memberDeclarationRepository.findReportWaitList(pageable);
        List<BoReportWaitListDto.Response.ReportInfo> boardReports = roommateBoardDeclarationRepository.findReportWaitList(pageable);

        return Stream.concat(memberReports.stream(), boardReports.stream()).sorted(Comparator.comparing(BoReportWaitListDto.Response.ReportInfo::getCreatedAt).reversed()).toList();
    }

    @Override
    public List<BoReportDoneListDto.Response.ReportInfo> findReportDoneList(Pageable pageable) {
        List<BoReportDoneListDto.Response.ReportInfo> memberReports = memberDeclarationRepository.findReportDoneList(pageable);
        List<BoReportDoneListDto.Response.ReportInfo> boardReports = roommateBoardDeclarationRepository.findReportDoneList(pageable);

        return Stream.concat(memberReports.stream(), boardReports.stream()).sorted(Comparator.comparing(BoReportDoneListDto.Response.ReportInfo::getCreatedAt).reversed()).toList();
    }

    @Override
    @Transactional
    public MemberDeclaration reportMember(Long reporterId, Long reportedId, String reason) {
        if (memberDeclarationRepository.existsByReporterIdAndReportedId(reporterId, reportedId)) {
            throw new BusinessException(MemberErrorCode.DECLARATION_DUPLICATE);
        }

        MemberDeclaration memberDeclaration = MemberDeclaration.builder()
                .reporterId(reporterId)
                .reportedId(reportedId)
                .reason(reason)
                .declarationType(DeclarationType.PENDING)
                .build();

        return memberDeclarationRepository.save(memberDeclaration);
    }

    @Override
    @Transactional(readOnly = true)
    public Long findReportedMemberId(Long declarationId) {
        return memberDeclarationRepository.findById(declarationId)
                .orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND))
                .getReportedId();
    }

    @Override
    @Transactional
    public void reportBoard(Long boardId, Long memberId, String reason) {
        roommateBoardDeclarationRepository.findByRoommateBoardIdAndMemberId(boardId, memberId)
                .ifPresent(declaration -> {
                    throw new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_DECLARATION_DUPLICATE);
                });

        RoommateBoardDeclaration roommateBoardDeclaration = RoommateBoardDeclaration.builder()
                .memberId(memberId)
                .roommateBoardId(boardId)
                .reason(reason)
                .declarationType(DeclarationType.PENDING)
                .build();

        roommateBoardDeclarationRepository.save(roommateBoardDeclaration);
    }

    @Override
    @Transactional
    public void reportHidden(Long id, ReportType type, String reason) {
        switch (type) {
            case BOARD -> roommateBoardDeclarationRepository.findById(id).orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND)).changeDeclarationType(DeclarationType.HIDDEN);
            case MEMBER -> memberDeclarationRepository.findById(id).orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND)).changeDeclarationType(DeclarationType.HIDDEN);
        }
    }

    @Override
    @Transactional
    public void reportNoAction(Long id, ReportType type) {
        switch (type) {
            case BOARD -> roommateBoardDeclarationRepository.findById(id).orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND)).changeDeclarationType(DeclarationType.NOACTION);
            case MEMBER -> memberDeclarationRepository.findById(id).orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND)).changeDeclarationType(DeclarationType.NOACTION);
        }
    }

    @Override
    @Transactional
    public void reportSuspended(Long id, ReportType type, String reason) {
        switch (type) {
            case BOARD -> roommateBoardDeclarationRepository.findById(id).orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND)).changeDeclarationType(DeclarationType.SUSPENDED, reason);
            case MEMBER -> memberDeclarationRepository.findById(id).orElseThrow(() -> new BusinessException(DeclarationErrorCode.DECLARATION_NOT_FOUND)).changeDeclarationType(DeclarationType.SUSPENDED);
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteForMembers(List<Long> memberIds) {
        memberDeclarationRepository.deleteByMemberIds(memberIds);
        roommateBoardDeclarationRepository.deleteByMemberIds(memberIds);
    }
    @Override
    @Transactional(readOnly = true)
    public int countMemberReports(Long memberId) {
        return Math.toIntExact(memberDeclarationRepository.countByReportedId(memberId));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteBoardReports(List<Long> boardIds) {
        if (!boardIds.isEmpty()) {
            roommateBoardDeclarationRepository.deleteByBoardIds(boardIds);
        }
    }
}
