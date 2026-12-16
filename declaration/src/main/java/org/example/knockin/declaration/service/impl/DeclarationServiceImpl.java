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
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeclarationServiceImpl implements DeclarationService {
    private final MemberDeclarationRepository memberDeclarationRepository;
    private final RoommateBoardDeclarationRepository roommateBoardDeclarationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<BoReportWaitListDto.Response.ReportInfo> findReportWaitList(Pageable pageable) {
        List<BoReportWaitListDto.Response.ReportInfo> memberReports = memberDeclarationRepository.findReportWaitList(pageable);
        List<BoReportWaitListDto.Response.ReportInfo> boardReports = roommateBoardDeclarationRepository.findReportWaitList(pageable);

        Map<Long, String> names = memberNames(Stream.concat(memberReports.stream(), boardReports.stream())
                .map(BoReportWaitListDto.Response.ReportInfo::getReporterId).toList());
        memberReports.forEach(report -> report.setReporter(names.get(report.getReporterId())));
        boardReports.forEach(report -> report.setReporter(names.get(report.getReporterId())));

        return Stream.concat(memberReports.stream(), boardReports.stream()).sorted(Comparator.comparing(BoReportWaitListDto.Response.ReportInfo::getCreatedAt).reversed()).toList();
    }

    @Override
    public List<BoReportDoneListDto.Response.ReportInfo> findReportDoneList(Pageable pageable) {
        List<BoReportDoneListDto.Response.ReportInfo> memberReports = memberDeclarationRepository.findReportDoneList(pageable);
        List<BoReportDoneListDto.Response.ReportInfo> boardReports = roommateBoardDeclarationRepository.findReportDoneList(pageable);

        Map<Long, Long> memberReporterIds = memberDeclarationRepository.findAllById(
                        memberReports.stream().map(BoReportDoneListDto.Response.ReportInfo::getId).toList()).stream()
                .collect(Collectors.toMap(MemberDeclaration::getId, MemberDeclaration::getReporterId));
        Map<Long, Long> boardReporterIds = roommateBoardDeclarationRepository.findAllById(
                        boardReports.stream().map(BoReportDoneListDto.Response.ReportInfo::getId).toList()).stream()
                .collect(Collectors.toMap(RoommateBoardDeclaration::getId, RoommateBoardDeclaration::getMemberId));
        Map<Long, String> names = memberNames(Stream.concat(memberReporterIds.values().stream(), boardReporterIds.values().stream()).toList());
        memberReports.forEach(report -> report.setReporter(names.get(memberReporterIds.get(report.getId()))));
        boardReports.forEach(report -> report.setReporter(names.get(boardReporterIds.get(report.getId()))));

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

    private Map<Long, String> memberNames(List<Long> memberIds) {
        if (memberIds.isEmpty()) return Map.of();
        return new MemberNamesQueryEvent(memberIds.stream().distinct().toList()).publish(eventPublisher).stream()
                .filter(row -> row.name() != null)
                .collect(Collectors.toMap(MemberWithNameRow::id, MemberWithNameRow::name, (first, ignored) -> first));
    }
}
