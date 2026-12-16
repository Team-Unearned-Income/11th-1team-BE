package org.example.knockin.board.service.impl;

import org.example.knockin.board.dto.BoardRegionDto;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoBoardDetailDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.dto.BoardListDto;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.repository.RoommateBoardRepository;
import org.example.knockin.board.repository.row.BackOfficeBoardListRow;
import org.example.knockin.board.repository.row.BasicInfoRow;
import org.example.knockin.board.repository.row.BoardBaseRow;
import org.example.knockin.board.repository.row.BoardListSourceRow;
import org.example.knockin.board.repository.row.BoardSearchScope;
import org.example.knockin.board.repository.row.EditFormRow;
import org.example.knockin.board.repository.row.MyRoommateBoardRow;
import org.example.knockin.member.event.BoardEligibleMembersQueryEvent;
import org.example.knockin.member.event.MemberBoardProfilesQueryEvent;
import org.example.knockin.member.event.MemberIdsByNameQueryEvent;
import org.example.knockin.member.event.MemberLatestNameQueryEvent;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.row.MemberBoardProfileRow;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.meta.event.RegionIdsQueryEvent;
import org.example.knockin.room.event.RoomTypeCatalogQueryEvent;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoommateBoardQueryService {
    private final RoommateBoardRepository roommateBoardRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Slice<BoardBaseRow> search(BoardListDto.Request request, Pageable pageable,
            LocalDateTime endDate, @Nullable Long requesterId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        String keyword = request.getKeyword();
        List<Long> keywordRoomTypeIds = List.of();
        List<Long> keywordRegionIds = List.of();
        if (StringUtils.hasText(keyword)) {
            String normalized = keyword.trim();
            keywordRoomTypeIds = roomTypes.values().stream()
                    .filter(type -> type.name().toLowerCase(Locale.ROOT).contains(normalized.toLowerCase(Locale.ROOT)))
                    .map(RoomTypeCatalogQueryEvent.Info::id).toList();
            keywordRegionIds = new RegionIdsQueryEvent(List.of(), normalized, true).publish(eventPublisher);
        }
        List<Long> regionIds = new RegionIdsQueryEvent(request.getRegionIds(), null, true).publish(eventPublisher);
        List<Long> eligibleMemberIds = new BoardEligibleMembersQueryEvent(requesterId, request.getGender())
                .publish(eventPublisher);
        BoardSearchScope scope = new BoardSearchScope(List.copyOf(roomTypes.keySet()), regionIds,
                keywordRoomTypeIds, keywordRegionIds, eligibleMemberIds);
        Slice<BoardListSourceRow> rows = roommateBoardRepository.search(request, pageable, endDate, requesterId, scope);
        Map<Long, MemberBoardProfileRow> profiles = memberProfiles(rows.stream().map(BoardListSourceRow::memberId).toList());
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(rows.stream().map(BoardListSourceRow::regionId).toList());
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(profiles.values().stream().map(MemberBoardProfileRow::fileId).toList());
        return rows.map(row -> {
            BoardRegionDto region = regionInfo(regions, row.regionId());
            MemberBoardProfileRow profile = profiles.get(row.memberId());
            return new BoardBaseRow(row.boardId(), row.title(), row.deposit(), row.monthlyRent(), row.managementCost(),
                    row.comeableDate(), row.hits(), roomTypes.get(row.roomTypeId()).name(),
                    region.name(), region.parentName(), region.grandParentName(), row.memberId(), profile == null ? null : profile.name(),
                    fileName(files, profile == null ? null : profile.fileId(), true), profile == null ? null : profile.birth(),
                    profile == null ? null : profile.gender(), row.createdAt());
        });
    }

    public Optional<BasicInfoRow> getBasicInfo(Long boardId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        return roommateBoardRepository.getBasicInfo(boardId)
                .filter(row -> row.roomTypeId() != null && roomTypes.containsKey(row.roomTypeId()))
                .flatMap(row -> {
                    MemberBoardProfileRow profile = memberProfiles(List.of(row.memberId())).get(row.memberId());
                    Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(Collections.singletonList(row.regionId()));
                    if (row.regionId() == null || !regions.containsKey(row.regionId())) return Optional.empty();
                    BoardRegionDto region = regionInfo(regions, row.regionId());
                    Map<Long, FileDetailsQueryEvent.Info> files = findFiles(Collections.singletonList(profile == null ? null : profile.fileId()));
                    return Optional.of(new BasicInfoRow(row.boardId(), row.title(), row.deposit(), row.managementCost(),
                            row.monthlyRent(), roomTypes.get(row.roomTypeId()).name(), region.name(), region.parentName(),
                            region.grandParentName(), row.comeableDateNegotiable(), row.comeableDate(), row.createdAt(),
                            row.hits(), row.contents(), row.memberId(), profile == null ? null : profile.name(),
                            fileName(files, profile == null ? null : profile.fileId(), true),
                            profile == null ? null : profile.birth(), profile == null ? null : profile.gender()));
                });
    }

    public Page<MyRoommateBoardRow> findMyBoardList(Pageable page, Long memberId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        List<Long> regionIds = new RegionIdsQueryEvent(List.of(), null, true).publish(eventPublisher);
        Page<BoardListSourceRow> rows = roommateBoardRepository.findMyBoardList(page, memberId,
                List.copyOf(roomTypes.keySet()), regionIds);
        Map<Long, MemberBoardProfileRow> profiles = memberProfiles(rows.stream().map(BoardListSourceRow::memberId).toList());
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(rows.stream().map(BoardListSourceRow::regionId).toList());
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(profiles.values().stream().map(MemberBoardProfileRow::fileId).toList());
        return rows.map(row -> {
            BoardRegionDto region = regionInfo(regions, row.regionId());
            MemberBoardProfileRow profile = profiles.get(row.memberId());
            return new MyRoommateBoardRow(row.boardId(), row.title(), row.deposit(), row.monthlyRent(), row.managementCost(),
                    row.comeableDate(), row.hits(), roomTypes.get(row.roomTypeId()).name(),
                    region.name(), region.parentName(), region.grandParentName(), row.memberId(), profile == null ? null : profile.name(),
                    fileName(files, profile == null ? null : profile.fileId(), true), profile == null ? null : profile.birth(),
                    profile == null ? null : profile.gender(), row.createdAt());
        });
    }

    public Optional<EditFormRow> getEditRow(Long boardId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        return roommateBoardRepository.getEditRow(boardId)
                .filter(row -> row.roomTypeId() != null && roomTypes.containsKey(row.roomTypeId()))
                .flatMap(row -> {
                    Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(Collections.singletonList(row.regionId()));
                    if (row.regionId() == null || !regions.containsKey(row.regionId())) return Optional.empty();
                    BoardRegionDto region = regionInfo(regions, row.regionId());
                    RoomTypeCatalogQueryEvent.Info roomType = roomTypes.get(row.roomTypeId());
                    return Optional.of(new EditFormRow(row.title(), row.deposit(), row.monthlyRent(), row.managementCost(),
                            row.roomTypeId(), roomType.name(), roomType.imageUrl(), row.regionId(), region.name(),
                            region.parentName(), region.grandParentName(), row.comeableDateNegotiable(),
                            row.comeableDate(), row.contents()));
                });
    }

    public List<BoBoardListDto.Response.BoardInfo> findBackOfficeBoardList(Pageable pageable, BoBoardListDto.Request request) {
        List<Long> keywordRegionIds = StringUtils.hasText(request.getSearchKeyword())
                ? new RegionIdsQueryEvent(List.of(), request.getSearchKeyword(), false).publish(eventPublisher)
                : List.of();
        List<Long> keywordMemberIds = StringUtils.hasText(request.getSearchKeyword())
                ? new MemberIdsByNameQueryEvent(request.getSearchKeyword()).publish(eventPublisher) : List.of();
        List<BackOfficeBoardListRow> rows = roommateBoardRepository.findBackOfficeBoardList(pageable, request, keywordRegionIds, keywordMemberIds);
        Map<Long, Long> writerIds = roommateBoardRepository.findAllById(rows.stream()
                        .map(BackOfficeBoardListRow::boardId).toList()).stream()
                .collect(Collectors.toMap(RoommateBoard::getId, RoommateBoard::getMemberId));
        Map<Long, String> names = memberNames(List.copyOf(writerIds.values()));
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(rows.stream().map(BackOfficeBoardListRow::regionId).toList());
        return rows.stream().map(row -> BoBoardListDto.Response.BoardInfo.builder()
                .id(row.boardId()).title(row.title()).writer(names.get(writerIds.get(row.boardId())))
                .region(backOfficeRegion(regionInfo(regions, row.regionId())))
                .comeableDate(row.comeableDate()).isDeleted(Boolean.TRUE.equals(row.deleted())).createdAt(row.createdAt())
                .comeableDateNegotiable(Boolean.TRUE.equals(row.comeableDateNegotiable())).build()).toList();
    }

    public BoBoardDetailDto.Response findBackOffcieBoard(Long id) {
        return roommateBoardRepository.findBackOffcieBoard(id).map(row -> {
            String writer = new MemberLatestNameQueryEvent(row.writerId()).publish(eventPublisher);
            Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(Collections.singletonList(row.regionId()));
            Map<Long, FileDetailsQueryEvent.Info> files = findFiles(Collections.singletonList(row.thumbnailFileId()));
            return BoBoardDetailDto.Response.builder()
                    .thumbnailImage(fileName(files, row.thumbnailFileId(), false))
                    .title(row.title()).writer(writer).writerId(row.writerId())
                    .region(backOfficeRegion(regionInfo(regions, row.regionId())))
                    .deposit(row.deposit()).monthlyRent(row.monthlyRent())
                    .comeableDateNegotiable(Boolean.TRUE.equals(row.comeableDateNegotiable()))
                    .comeableDate(row.comeableDate()).createdAt(row.createdAt())
                    .hits(row.hits()).isDeleted(Boolean.TRUE.equals(row.deleted())).build();
        }).orElse(null);
    }

    private Map<Long, MemberBoardProfileRow> memberProfiles(List<Long> memberIds) {
        List<Long> ids = memberIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) return Map.of();
        return new MemberBoardProfilesQueryEvent(ids).publish(eventPublisher).stream()
                .collect(Collectors.toMap(MemberBoardProfileRow::memberId, profile -> profile));
    }

    private Map<Long, String> memberNames(List<Long> memberIds) {
        List<Long> ids = memberIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) return Map.of();
        return new MemberNamesQueryEvent(ids).publish(eventPublisher).stream()
                .filter(row -> row.name() != null)
                .collect(Collectors.toMap(MemberWithNameRow::id, MemberWithNameRow::name, (first, ignored) -> first));
    }

    private Map<Long, RegionHierarchyQueryEvent.Info> findRegions(List<Long> regionIds) {
        List<Long> ids = regionIds.stream().filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new RegionHierarchyQueryEvent(ids).publish(eventPublisher);
    }

    private BoardRegionDto regionInfo(Map<Long, RegionHierarchyQueryEvent.Info> regions, Long id) {
        RegionHierarchyQueryEvent.Info info = id == null ? null : regions.get(id);
        return info == null ? new BoardRegionDto(null, null, null)
                : new BoardRegionDto(info.name(), info.parentName(), info.grandParentName());
    }

    private Map<Long, FileDetailsQueryEvent.Info> findFiles(List<Long> fileIds) {
        List<Long> ids = fileIds.stream().filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new FileDetailsQueryEvent(ids).publish(eventPublisher);
    }

    private String fileName(Map<Long, FileDetailsQueryEvent.Info> files, Long id, boolean activeOnly) {
        FileDetailsQueryEvent.Info info = id == null ? null : files.get(id);
        return info == null || (activeOnly && !Boolean.FALSE.equals(info.deleted())) ? null : info.savedFileName();
    }

    private String backOfficeRegion(BoardRegionDto region) {
        return Objects.toString(region.grandParentName(), "") + " " + Objects.toString(region.parentName(), "")
                + " " + Objects.toString(region.name(), "");
    }
}
