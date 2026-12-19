package org.example.knockin.board.service.impl;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.event.BoardModerationAlarmEvent;
import org.example.knockin.board.config.RoommateBoardPolicy;
import org.example.knockin.board.dto.BoBoardDetailDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.dto.BoardDetailDto.Response.Condition;
import org.example.knockin.board.dto.BoardDetailDto.Response.ConditionWeight;
import org.example.knockin.board.dto.BoardDetailDto.Response.FileDetailDto;
import org.example.knockin.board.dto.BoardDetailDto.Response.Lifestyle;
import org.example.knockin.board.dto.BoardDetailDto.Response.RoomExtraOptionInfo;
import org.example.knockin.board.dto.BoardDetailDto;
import org.example.knockin.board.dto.BoardDto.Request.FileDto;
import org.example.knockin.board.dto.BoardDto.Response;
import org.example.knockin.board.dto.BoardDto;
import org.example.knockin.board.dto.BoardEditDto.Response.RegionInfo;
import org.example.knockin.board.dto.BoardEditDto.Response.RoomTypeInfo;
import org.example.knockin.board.dto.BoardEditDto;
import org.example.knockin.board.dto.BoardListDto;
import org.example.knockin.board.dto.BoardModifyDto.Request.ExistingFileDto;
import org.example.knockin.board.dto.BoardModifyDto.Request.NewFileDto;
import org.example.knockin.board.dto.BoardModifyDto;
import org.example.knockin.board.dto.BoardPreSignedDto;
import org.example.knockin.board.dto.BoardPreSignedModifyDto;
import org.example.knockin.board.dto.MyBoardListDto;
import org.example.knockin.board.entity.BoardAlarmTemplate;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.entity.RoommateBoardBadgeType;
import org.example.knockin.board.entity.RoommateBoardFile;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.board.event.BoardKeywordSearchedEvent;
import org.example.knockin.board.repository.RoommateBoardRepository;
import org.example.knockin.board.repository.row.BasicInfoRow;
import org.example.knockin.board.repository.row.BoardBaseRow;
import org.example.knockin.board.repository.row.BoardInterestCountRow;
import org.example.knockin.board.repository.row.BoardThumbnailRow;
import org.example.knockin.board.repository.row.EditFormRow;
import org.example.knockin.board.repository.row.MyRoommateBoardRow;
import org.example.knockin.board.service.RoommateBoardService;
import org.example.knockin.declaration.dto.MemberReportDto;
import org.example.knockin.declaration.dto.ReportDto;
import org.example.knockin.declaration.event.BoardReportRequestedEvent;
import org.example.knockin.declaration.event.BoardReportsDeleteEvent;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.CommonErrorCode;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.global.exception.RoommateBoardErrorCode;
import org.example.knockin.global.util.DateUtils;
import org.example.knockin.global.util.StringUtils;
import org.example.knockin.life.event.MemberBoardLifestyleQueryEvent;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.example.knockin.mate.event.RoommateMatchingDetailQueryEvent;
import org.example.knockin.mate.event.RoommateMatchingLikeEvent;
import org.example.knockin.mate.event.RoommateMatchingListQueryEvent;
import org.example.knockin.mate.event.RoommateMatchingReportEvent;
import org.example.knockin.member.event.MemberExistsQueryEvent;
import org.example.knockin.meta.event.RegionExistsQueryEvent;
import org.example.knockin.room.event.RoomTypeExistsQueryEvent;
import org.example.knockin.util.dto.Compatibility;
import org.example.knockin.util.dto.MatchDetailDto;
import org.example.knockin.util.dto.MatchDto;
import org.example.knockin.util.dto.MatchListDto;
import org.example.knockin.util.event.RoommateCompatibilityQueryEvent;
import org.example.knockin.verification.entity.AuthenticationType;
import org.example.knockin.verification.event.MemberAuthenticationTypesQueryEvent;
import org.example.knockin.verification.event.MemberAuthenticationsQueryEvent;
import org.example.knockin.verification.repository.row.MemberAuthenticationRow;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoommateBoardServiceImpl implements RoommateBoardService {
    private final RoommateBoardRepository roommateBoardRepository;
    private final RoommateBoardQueryService roommateBoardQueryService;
    private final RoommateBoardFileServiceImpl roommateBoardFileService;
    private final RoommateBoardOptionServiceImpl roommateBoardOptionService;
    private final RoommateBoardInterestServiceImpl roommateBoardInterestService;
    private final RoommateBoardPolicy roommateBoardPolicy;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Slice<MatchListDto.Response> findMatchingList(@Nullable Long memberId, MatchListDto.Request request) {
        return new RoommateMatchingListQueryEvent(memberId, request).publish(eventPublisher);
    }

    @Override
    public MatchDetailDto.Response findMatchingDetail(Long targetMemberId, @Nullable Long requesterId) {
        return new RoommateMatchingDetailQueryEvent(targetMemberId, requesterId).publish(eventPublisher);
    }

    @Override
    @Transactional
    public MatchDto.Response likeMatching(Long senderId, Long receiverId) {
        return new RoommateMatchingLikeEvent(senderId, receiverId).publish(eventPublisher);
    }

    @Override
    @Transactional
    public MemberReportDto.Response reportMatching(Long reporterId, Long reportedId, MemberReportDto.Request request) {
        return new RoommateMatchingReportEvent(reporterId, reportedId, request).publish(eventPublisher);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteForMembers(List<Long> memberIds) {
        if (memberIds.isEmpty()) return;
        List<Long> boardIds = roommateBoardRepository.findIdsByMemberIds(memberIds);
        new BoardReportsDeleteEvent(boardIds).publish(eventPublisher);
        roommateBoardRepository.deleteForMembers(memberIds);
    }

    @Override
    public Long findExistingBoardId(Long boardId) {
        return findById(boardId).getId();
    }

    @Override
    public List<Long> findBoardIdsByMemberIds(List<Long> memberIds) {
        return roommateBoardRepository.findIdsByMemberIds(memberIds);
    }

    public RoommateBoard findById(Long id) {
        return roommateBoardRepository.findById(id)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));
    }

    @Override
    @Transactional
    public BoardDto.Response save(BoardDto.Request request, Long memberId, List<MultipartFile> files) {
        Long validatedMemberId = new MemberExistsQueryEvent(memberId).publish(eventPublisher);

        Long roomTypeId = new RoomTypeExistsQueryEvent(request.getRoomTypeId()).publish(eventPublisher);

        Long regionId = new RegionExistsQueryEvent(request.getRegionId()).publish(eventPublisher);

        List<FileDto> fileDtos = request.getImages();

        if (fileDtos != null && !fileDtos.isEmpty()) {
            validateImageMaxCount(fileDtos.size());
            validateThumbnailCount(fileDtos.stream().filter(FileDto::isThumbnail).count());
        }

        List<MultipartFile> imageFiles = toImageFilesFromSaveRequest(fileDtos, files);
        List<Boolean> thumbnails = toThumbnailsFromSaveRequest(fileDtos);
        RoommateBoard savedRoommateBoard = saveRoommateBoard(request, validatedMemberId, roomTypeId, regionId);
        saveRoommateBoardFiles(savedRoommateBoard, imageFiles, thumbnails);

        roommateBoardOptionService.saveByExtraOptionsIds(savedRoommateBoard, request.getExtraOptionIds());

        return new BoardDto.Response(savedRoommateBoard.getUpdatedAt());
    }

    @Override
    @Transactional
    public BoardPreSignedDto.Response saveBoardPreSigned(BoardPreSignedDto.Request request, Long memberId) {
        List<BoardPreSignedDto.Request.FileDto> images = request.getImages() == null ? List.of() : request.getImages();

        if (!images.isEmpty()) {
            validateImageMaxCount(images.size());
            Set<String> keys = new HashSet<>();
            for (BoardPreSignedDto.Request.FileDto image : images) {
                if (image == null || !keys.add(image.getFileKey())) {
                    throw new BusinessException(FileErrorCode.FILE_UPLOAD_INVALID);
                }
            }
            validateThumbnailCount(images.stream().filter(BoardPreSignedDto.Request.FileDto::isThumbnail).count());
        }

        Long validatedMemberId = new MemberExistsQueryEvent(memberId).publish(eventPublisher);
        Long roomTypeId = new RoomTypeExistsQueryEvent(request.getRoomTypeId()).publish(eventPublisher);
        Long regionId = new RegionExistsQueryEvent(request.getRegionId()).publish(eventPublisher);
        RoommateBoard board = roommateBoardRepository.save(RoommateBoard.builder()
                .memberId(validatedMemberId).title(request.getTitle()).contents(request.getContents())
                .deposit(request.getDeposit()).monthlyRent(request.getMountlyRent()).managementCost(request.getManagementCost())
                .roomTypeId(roomTypeId).regionId(regionId).comeableDateNegotiable(request.getComeableDateNegotiable())
                .comeableDate(request.getComeableDate()).build());
        roommateBoardOptionService.saveByExtraOptionsIds(board, request.getExtraOptionIds());
        roommateBoardFileService.saveAllPreSigned(board, images, memberId);

        return new BoardPreSignedDto.Response(board.getUpdatedAt());
    }

    private void validateImageMaxCount(long imageCount) {
        int imageMaxCount = roommateBoardPolicy.getImageMaxCount();
        if (imageCount > imageMaxCount) {
            throw new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_FILE_COUNT_EXCEEDED, imageMaxCount);
        }
    }

    private void validateThumbnailCount(long thumbnailCount) {
        int thumbnailImageMaxCount = roommateBoardPolicy.getThumbnailImageMaxCount();
        if (thumbnailCount != thumbnailImageMaxCount) {
            throw new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_FILE_COUNT_THUMBNAIL_EXCEEDED, thumbnailImageMaxCount);
        }
    }

    private RoommateBoard saveRoommateBoard(BoardDto.Request request, Long memberId, Long roomTypeId, Long regionId) {
        RoommateBoard roommateBoard = RoommateBoard.builder()
                .memberId(memberId)
                .title(request.getTitle())
                .contents(request.getContents())
                .deposit(request.getDeposit())
                .monthlyRent(request.getMountlyRent())
                .managementCost(request.getManagementCost())
                .roomTypeId(roomTypeId)
                .regionId(regionId)
                .comeableDateNegotiable(request.getComeableDateNegotiable())
                .comeableDate(request.getComeableDate())
                .build();

        return roommateBoardRepository.save(roommateBoard);
    }

    private void saveRoommateBoardFiles(RoommateBoard roommateBoard, List<MultipartFile> imageFiles, List<Boolean> thumbnails) {
        if (imageFiles.isEmpty()) return;

        try {
            roommateBoardFileService.saveAll(roommateBoard, imageFiles, thumbnails);
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Slice<BoardListDto.Response> getBoardList(BoardListDto.Request request, Pageable pageable, @Nullable Long requesterId) {
        validateLikedOnlyRequest(request.getLikedOnly(), requesterId);
        publishBoardKeywordSearchedEvent(requesterId, request.getKeyword());

        LocalDateTime endDate = LocalDateTime.now()
                .minusDays(roommateBoardPolicy.getComeableDateVisibleGraceDays());
        Slice<BoardBaseRow> baseRows = roommateBoardQueryService.search(request, pageable, endDate, requesterId);

        if (baseRows.isEmpty()) {
            return new SliceImpl<>(List.of(), pageable, baseRows.hasNext());
        }

        List<Long> boardIds = baseRows.stream()
                .map(BoardBaseRow::boardId)
                .toList();
        List<Long> memberIds = baseRows.stream()
                .map(BoardBaseRow::memberId)
                .distinct()
                .toList();

        Map<Long, String> thumbnailByBoardId = roommateBoardFileService.findThumbnailsByBoardIds(boardIds).stream()
                .collect(Collectors.toMap(
                        BoardThumbnailRow::boardId,
                        BoardThumbnailRow::imageUrl,
                        (first, second) -> first
                ));
        Map<Long, List<AuthenticationType>> authenticationsByMemberId =
                findAuthentications(memberIds).stream()
                        .collect(Collectors.groupingBy(
                                MemberAuthenticationRow::memberId,
                                Collectors.mapping(MemberAuthenticationRow::type, Collectors.toList())
                        ));
        Set<Long> interestedBoardIds = findInterestedBoardIds(requesterId, boardIds);

        Map<Long, Long> activeInterestCountByBoardId =
                roommateBoardInterestService.findActiveInterestCountsByBoardIds(boardIds)
                .stream()
                .collect(Collectors.toMap(
                        BoardInterestCountRow::boardId,
                        BoardInterestCountRow::count,
                        (first, second) -> first));

        return baseRows.map(row -> toResponse(
                row,
                thumbnailByBoardId,
                authenticationsByMemberId,
                interestedBoardIds,
                activeInterestCountByBoardId
        ));
    }

    private void validateLikedOnlyRequest(Boolean likedOnly, @Nullable Long requesterId) {
        if (Boolean.TRUE.equals(likedOnly) && requesterId == null) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
    }

    private Set<Long> findInterestedBoardIds(@Nullable Long requesterId, List<Long> boardIds) {
        if (requesterId == null || boardIds.isEmpty()) {
            return Set.of();
        }
        return Set.copyOf(roommateBoardInterestService.findActiveBoardIdsByMemberIdAndBoardIds(requesterId, boardIds));
    }

    private void publishBoardKeywordSearchedEvent(@Nullable Long requesterId, @Nullable String keyword) {
        if (requesterId == null || keyword == null || keyword.isBlank()) return;
        eventPublisher.publishEvent(new BoardKeywordSearchedEvent(requesterId, keyword));
    }

    private List<RoommateBoardBadgeType> getBadges(long activeInterestCount) {
        List<RoommateBoardBadgeType> badges = new ArrayList<>();
        if (activeInterestCount >= roommateBoardPolicy.getHotBadgeMinInterestCount()) {
            badges.add(RoommateBoardBadgeType.HOT);
        }
        return badges;
    }

    private BoardListDto.Response toResponse(
            BoardBaseRow row,
            Map<Long, String> thumbnailByBoardId,
            Map<Long, List<AuthenticationType>> authenticationsByMemberId,
            Set<Long> interestedBoardIds,
            Map<Long, Long> activeInterestCountByBoardId
    ) {
        return BoardListDto.Response.builder()
                .id(row.boardId())
                .imageUrl(thumbnailByBoardId.get(row.boardId()))
                .title(row.title())
                .deposit(row.deposit())
                .monthlyRent(row.monthlyRent())
                .managementCost(row.managementCost())
                .roomTypes(List.of(row.roomTypeName()))
                .comeableDate(row.comeableDate())
                .regionFullName(StringUtils.parseToRegionFullName(
                        row.grandParentRegionName(),
                        row.parentRegionName(),
                        row.regionName()
                ))
                .memberId(row.memberId())
                .memberName(row.memberName())
                .memberProfileImageUrl(row.memberProfileImageUrl())
                .memberAge(row.memberBirth() == null ? null : DateUtils.calculateAge(row.memberBirth()))
                .gender(row.memberGender())
                .authentications(authenticationsByMemberId.getOrDefault(row.memberId(), List.of()))
                .hits(row.hits())
                .badges(getBadges(activeInterestCountByBoardId.getOrDefault(row.boardId(), 0L)))
                .interested(interestedBoardIds.contains(row.boardId()))
                .createdAt(row.createdAt())
                .build();
    }

    @Override
    @Transactional
    public BoardDetailDto.Response getBoardDetail(Long boardId, Long memberId) {
        increaseHits(boardId);

        BasicInfoRow basicInfoRow = roommateBoardQueryService.getBasicInfo(boardId)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));

        Long ownerId = basicInfoRow.memberId();

        List<BoardDetailDto.Response.FileDetailDto> images = roommateBoardFileService.findFileDetailDtoByBoardId(boardId);
        List<RoomExtraOptionInfo> roomExtraOptions = roommateBoardOptionService.findExtraOptionsByBoardId(boardId);
        MemberBoardLifestyleQueryEvent.Details details = new MemberBoardLifestyleQueryEvent(ownerId, false).publish(eventPublisher);
        List<MatchingLifestyleRow> lifestyleRows = details.lifestyles();
        List<MatchingPreferenceConditionRow> conditionRows = details.conditions();
        List<MatchingPreferenceConditionWeightRow> conditionWeightRows = details.weights();

        List<Lifestyle> lifestyles = lifestyleRows.stream()
                .filter(row -> Objects.equals(row.memberId(), ownerId))
                .map(this::toLifestyle)
                .toList();
        List<Condition> conditions = conditionRows.stream()
                .filter(row -> Objects.equals(row.memberId(), ownerId))
                .map(this::toCondition)
                .toList();
        List<ConditionWeight> conditionWeights = conditionWeightRows.stream()
                .filter(row -> Objects.equals(row.memberId(), ownerId))
                .map(this::toConditionWeight)
                .toList();
        Compatibility compatibility = new RoommateCompatibilityQueryEvent(memberId, ownerId).publish(eventPublisher).orElse(null);
        List<AuthenticationType> authenticationTypes = findAuthenticationTypes(ownerId);

        boolean interested = roommateBoardInterestService.existsActiveByBoardIdAndMemberId(boardId, memberId);
        boolean mine = ownerId.equals(memberId);

        long activeInterestCount = roommateBoardInterestService.findActiveInterestCountsByBoardIds(List.of(boardId)).stream()
                .filter(row -> Objects.equals(row.boardId(), boardId))
                .map(BoardInterestCountRow::count)
                .findFirst()
                .orElse(0L);
        List<RoommateBoardBadgeType> badges = getBadges(activeInterestCount);

        return toResponse(
                basicInfoRow,
                images,
                roomExtraOptions,
                lifestyles,
                conditions,
                conditionWeights,
                authenticationTypes,
                compatibility,
                interested,
                mine,
                badges
        );
    }

    private Lifestyle toLifestyle(MatchingLifestyleRow row) {
        return Lifestyle.builder()
                .lifestyleId(row.lifestyleId())
                .name(row.name())
                .value(row.value())
                .description(row.description())
                .type(row.type())
                .imageUrl(row.imageUrl())
                .build();
    }

    private Condition toCondition(MatchingPreferenceConditionRow row) {
        return Condition.builder()
                .conditionId(row.conditionId())
                .name(row.name())
                .value(row.value())
                .description(row.description())
                .type(row.type())
                .imageUrl(row.imageUrl())
                .build();
    }

    private ConditionWeight toConditionWeight(MatchingPreferenceConditionWeightRow row) {
        return ConditionWeight.builder()
                .weightConditionId(row.conditionWeightId())
                .name(row.name())
                .imageUrl(row.imageUrl())
                .build();
    }

    private BoardDetailDto.Response toResponse(
            BasicInfoRow basicInfoRow,
            List<BoardDetailDto.Response.FileDetailDto> images,
            List<RoomExtraOptionInfo> roomExtraOptions,
            List<Lifestyle> lifestyles,
            List<Condition> conditions,
            List<ConditionWeight> conditionWeights,
            List<AuthenticationType> authentications,
            Compatibility compatibility,
            boolean interested,
            boolean mine,
            List<RoommateBoardBadgeType> badges
    ) {

        String regionFullName = StringUtils.parseToRegionFullName(
                basicInfoRow.grandParentRegionName(),
                basicInfoRow.parentRegionName(),
                basicInfoRow.regionName());

        int memberAge = DateUtils.calculateAge(basicInfoRow.birth());

        return BoardDetailDto.Response.builder()
                .boardId(basicInfoRow.boardId())
                .images(images)
                .title(basicInfoRow.title())
                .deposit(basicInfoRow.deposit())
                .managementCost(basicInfoRow.managementCost())
                .monthlyRent(basicInfoRow.monthlyRent())
                .roomTypeName(basicInfoRow.roomTypeName())
                .regionFullName(regionFullName)
                .createdAt(basicInfoRow.createdAt())
                .hits(basicInfoRow.hits())
                .contents(basicInfoRow.contents())
                .roomExtraOptions(roomExtraOptions)
                .lifeStyles(lifestyles)
                .conditions(conditions)
                .conditionWeights(conditionWeights)
                .memberId(basicInfoRow.memberId())
                .memberName(basicInfoRow.memberName())
                .memberProfileImageUrl(basicInfoRow.memberProfileImageUrl())
                .memberAge(memberAge)
                .gender(basicInfoRow.gender())
                .authentications(authentications)
                .compatibility(compatibility)
                .interested(interested)
                .comeableDateNegotiable(basicInfoRow.comeableDateNegotiable())
                .comeableDate(basicInfoRow.comeableDate())
                .mine(mine)
                .badges(badges)
                .build();
    }

    private void increaseHits(Long boardId) {
        int counts = roommateBoardRepository.increaseHitsById(boardId);
        if (counts == 0) throw new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND);
    }

    @Override
    public BoardEditDto.Response getEditForm(Long memberId, Long boardId) {
        EditFormRow row = roommateBoardQueryService.getEditRow(boardId)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));

        List<FileDetailDto> images = roommateBoardFileService.findFileDetailDtoByBoardId(boardId);
        List<RoomExtraOptionInfo> roomExtraOptions = roommateBoardOptionService.findExtraOptionsByBoardId(boardId);

        MemberBoardLifestyleQueryEvent.Details details = new MemberBoardLifestyleQueryEvent(memberId, true).publish(eventPublisher);
        List<Lifestyle> lifestyles = details.lifestyles().stream().map(this::toLifestyle).toList();
        List<Condition> conditions = details.conditions().stream().map(this::toCondition).toList();
        List<ConditionWeight> conditionWeights = details.weights().stream().map(this::toConditionWeight).toList();

        return BoardEditDto.Response.builder()
                .images(images)
                .title(row.title())
                .deposit(row.deposit())
                .monthlyRent(row.monthlyRent())
                .managementCost(row.managementCost())
                .roomType(RoomTypeInfo.builder()
                        .roomTypeId(row.roomTypeId())
                        .name(row.roomTypeName())
                        .imageUrl(row.roomTypeImageUrl())
                        .build())
                .region(new RegionInfo(row.regionId(), StringUtils.parseToRegionFullName(
                        row.grandParentRegionName(),
                        row.parentRegionName(),
                        row.regionName())))
                .comeableDateNegotiable(row.comeableDateNegotiable())
                .comeableDate(row.comeableDate())
                .roomExtraOptions(roomExtraOptions)
                .contents(row.contents())
                .lifeStyles(lifestyles)
                .conditions(conditions)
                .conditionWeights(conditionWeights)
                .build();
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public BoardModifyDto.Response modify(Long memberId, Long boardId, BoardModifyDto.Request request,
                                          @Nullable List<MultipartFile> files) {
        RoommateBoard roommateBoard = roommateBoardRepository.findById(boardId)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));

        checkingIsOwner(roommateBoard, memberId);

        Long roomTypeId = new RoomTypeExistsQueryEvent(request.getRoomTypeId()).publish(eventPublisher);
        Long regionId = new RegionExistsQueryEvent(request.getRegionId()).publish(eventPublisher);

        roommateBoard.modifyBasicInfo(request);
        roommateBoard.modifyRoomType(roomTypeId);
        roommateBoard.modifyRegion(regionId);

        List<RoommateBoardOption> existingBoardOptions = roommateBoardOptionService.findWithRoomExtraOptionByBoardId(boardId);
        roommateBoardOptionService.deleteByExtraOptionIds(existingBoardOptions, request.getDeleteExtraOptionIds());
        roommateBoardOptionService.saveByExtraOptionsIds(roommateBoard, request.getNewExtraOptionIds());

        List<RoommateBoardFile> existingBoardFiles = roommateBoardFileService.findAllByRoommateBoard(roommateBoard);
        Map<Long, ExistingFileDto> existingFileDtoMap = toExistingImageMap(request.getExistingImages());
        syncExistingImages(existingBoardFiles, existingFileDtoMap);

        List<NewFileDto> newFileDtos = request.getNewImages();
        saveNewBoardFiles(roommateBoard, newFileDtos, files);

        validateBoardFileResult(roommateBoard);

        return new BoardModifyDto.Response(LocalDateTime.now());
    }

    @Override
    @Transactional
    public BoardPreSignedModifyDto.Response modifyBoardPreSigned(Long memberId, Long boardId, BoardPreSignedModifyDto.Request request) {
        RoommateBoard board = roommateBoardRepository.findByIdForUpdate(boardId).orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));
        checkingIsOwner(board, memberId);

        List<RoommateBoardFile> currentFiles = roommateBoardFileService.findAllByRoommateBoard(board);
        List<ExistingFileDto> existingImages = request.getExistingImages() == null ? List.of() : request.getExistingImages();
        List<BoardPreSignedModifyDto.Request.FileDto> newImages = request.getNewImages() == null ? List.of() : request.getNewImages();
        Set<Long> currentFileIds = currentFiles.stream().map(RoommateBoardFile::getId).collect(Collectors.toSet());
        Set<Long> retainedIds = new HashSet<>();

        for (ExistingFileDto image : existingImages) {
            if (image == null || image.getBoardFileId() == null || !currentFileIds.contains(image.getBoardFileId()) || !retainedIds.add(image.getBoardFileId())) {
                throw new BusinessException(FileErrorCode.FILE_UPLOAD_INVALID);
            }
        }

        List<String> currentFileNames = newImages.isEmpty() ? List.of() : roommateBoardFileService.findSavedFileNames(currentFiles);
        Set<String> newKeys = new HashSet<>();
        for (BoardPreSignedModifyDto.Request.FileDto image : newImages) {
            if (image == null || image.getFileKey() == null || image.getFileKey().isBlank() || !newKeys.add(image.getFileKey()) || currentFileNames.stream().anyMatch(fileName -> fileName.endsWith("/" + image.getFileKey()))) {
                throw new BusinessException(FileErrorCode.FILE_UPLOAD_INVALID);
            }
        }

        int imageCount = existingImages.size() + newImages.size();
        validateImageMaxCount(imageCount);
        if (imageCount > 0) {
            validateThumbnailCount(existingImages.stream().filter(ExistingFileDto::isThumbnail).count() + newImages.stream().filter(BoardPreSignedModifyDto.Request.FileDto::isThumbnail).count());
        }

        Long roomTypeId = new RoomTypeExistsQueryEvent(request.getRoomTypeId()).publish(eventPublisher);
        Long regionId = new RegionExistsQueryEvent(request.getRegionId()).publish(eventPublisher);
        board.modifyBasicInfo(request);
        board.modifyRoomType(roomTypeId);
        board.modifyRegion(regionId);

        List<RoommateBoardOption> existingOptions = roommateBoardOptionService.findWithRoomExtraOptionByBoardId(boardId);
        roommateBoardOptionService.deleteByExtraOptionIds(existingOptions, request.getDeleteExtraOptionIds());
        roommateBoardOptionService.saveByExtraOptionsIds(board, request.getNewExtraOptionIds());
        syncExistingImages(currentFiles, toExistingImageMap(existingImages));
        roommateBoardFileService.saveAllModifyPreSigned(board, newImages, memberId);

        return new BoardPreSignedModifyDto.Response(LocalDateTime.now());
    }

    private void checkingIsOwner(RoommateBoard roommateBoard, Long memberId) {
        if (!Objects.equals(roommateBoard.getMemberId(), memberId)) {
            throw new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_FORBIDDEN);
        }
    }

    private Map<Long, ExistingFileDto> toExistingImageMap(List<ExistingFileDto> existingImages) {
        if (existingImages == null || existingImages.isEmpty()) {
            return Map.of();
        }

        return existingImages.stream()
                .collect(Collectors.toMap(
                        ExistingFileDto::getBoardFileId,
                        Function.identity(),
                        (first, second) -> first)
                );
    }

    private void syncExistingImages(List<RoommateBoardFile> existingBoardFiles,
                                    Map<Long, ExistingFileDto> existingFileDtoMap) {
        for (RoommateBoardFile boardFile : existingBoardFiles) {
            ExistingFileDto dto = existingFileDtoMap.get(boardFile.getId());

            if (dto == null) {
                softDeleteBoardFile(boardFile);
            } else {
                boardFile.modifyIsThumbnail(dto.isThumbnail());
            }
        }
    }

    private void softDeleteBoardFile(RoommateBoardFile boardFile) {
        roommateBoardFileService.softDelete(boardFile);
    }

    private void saveNewBoardFiles(RoommateBoard roommateBoard, List<NewFileDto> fileDtos,
                                   @Nullable List<MultipartFile> files) {
        if (fileDtos == null || fileDtos.isEmpty()) {
            return;
        }

        try {
            roommateBoardFileService.saveAll(
                    roommateBoard,
                    toImageFilesFromModifyRequest(fileDtos, files),
                    toThumbnailsFromModifyRequest(fileDtos));
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    private List<MultipartFile> toImageFilesFromSaveRequest(
            @Nullable List<FileDto> fileDtos,
            @Nullable List<MultipartFile> files) {
        if (fileDtos == null || fileDtos.isEmpty()) {
            return List.of();
        }

        Set<Integer> usedFileIndexes = new HashSet<>();
        return fileDtos.stream()
                .map(fileDto -> getImageFile(fileDto.getFileIndex(), files, usedFileIndexes))
                .toList();
    }

    private List<Boolean> toThumbnailsFromSaveRequest(@Nullable List<FileDto> fileDtos) {
        if (fileDtos == null || fileDtos.isEmpty()) {
            return List.of();
        }

        return fileDtos.stream()
                .map(FileDto::isThumbnail)
                .toList();
    }

    private List<MultipartFile> toImageFilesFromModifyRequest(
            List<NewFileDto> fileDtos,
            @Nullable List<MultipartFile> files) {
        Set<Integer> usedFileIndexes = new HashSet<>();
        return fileDtos.stream()
                .map(fileDto -> getImageFile(fileDto.getFileIndex(), files, usedFileIndexes))
                .toList();
    }

    private List<Boolean> toThumbnailsFromModifyRequest(List<NewFileDto> fileDtos) {
        return fileDtos.stream()
                .map(NewFileDto::isThumbnail)
                .toList();
    }

    private MultipartFile getImageFile(Integer fileIndex, @Nullable List<MultipartFile> files,
                                       Set<Integer> usedFileIndexes) {
        if (fileIndex == null || fileIndex < 0 || files == null || fileIndex >= files.size()) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }

        if (!usedFileIndexes.add(fileIndex)) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }

        return files.get(fileIndex);
    }

    private void validateBoardFileResult(RoommateBoard roommateBoard) {
        List<RoommateBoardFile> roommateBoardFiles = roommateBoardFileService.findAllByRoommateBoard(roommateBoard);
        if (roommateBoardFiles.isEmpty()) return;
        validateImageMaxCount(roommateBoardFiles.size());
        validateThumbnailCount(roommateBoardFiles.stream().filter(RoommateBoardFile::getIsThumbnail).count());
    }

    @Override
    public Page<MyBoardListDto.Response.BoardItem> getMyBoardList(Pageable pageable, Long memberId) {
        Page<MyRoommateBoardRow> rawPage = roommateBoardQueryService.findMyBoardList(pageable, memberId);

        List<Long> boardIds = rawPage.stream().map(MyRoommateBoardRow::getBoardId).toList();
        List<Long> memberIds = rawPage.stream().map(MyRoommateBoardRow::getMemberId).distinct().toList();

        Map<Long, String> thumbnailByBoardId = roommateBoardFileService.findThumbnailsByBoardIds(boardIds).stream()
                .collect(Collectors.toMap(
                        BoardThumbnailRow::boardId,
                        BoardThumbnailRow::imageUrl,
                        (first, second) -> first
                ));
        Map<Long, List<AuthenticationType>> authenticationsByMemberId =
                findAuthentications(memberIds).stream()
                        .collect(Collectors.groupingBy(
                                MemberAuthenticationRow::memberId,
                                Collectors.mapping(MemberAuthenticationRow::type, Collectors.toList())
                        ));
        Set<Long> interestedBoardIds = findInterestedBoardIds(memberId, boardIds);

        Map<Long, Long> activeInterestCountByBoardId =
                roommateBoardInterestService.findActiveInterestCountsByBoardIds(boardIds)
                        .stream()
                        .collect(Collectors.toMap(
                                BoardInterestCountRow::boardId,
                                BoardInterestCountRow::count,
                                (first, second) -> first));

        List<MyBoardListDto.Response.BoardItem> boardItems = rawPage.getContent().stream().map(row -> {
            return MyBoardListDto.Response.BoardItem.builder()
                    .id(row.getBoardId())
                    .imageUrl(thumbnailByBoardId.get(row.getBoardId()))
                    .title(row.getTitle())
                    .deposit(row.getDeposit())
                    .monthlyRent(row.getMonthlyRent())
                    .managementCost(row.getManagementCost())
                    .roomTypes(List.of(row.getRoomTypeName()))
                    .comeableDate(row.getComeableDate())
                    .regionFullName(StringUtils.parseToRegionFullName(
                            row.getGrandParentRegionName(),
                            row.getParentRegionName(),
                            row.getRegionName()
                    ))
                    .memberId(row.getMemberId())
                    .memberName(row.getMemberName())
                    .memberProfileImageUrl(row.getMemberProfileImageUrl())
                    .memberAge(row.getMemberBirth() == null ? null : DateUtils.calculateAge(row.getMemberBirth()))
                    .gender(row.getMemberGender())
                    .authentications(authenticationsByMemberId.getOrDefault(row.getMemberId(), List.of()))
                    .hits(row.getHits())
                    .badges(getBadges(activeInterestCountByBoardId.getOrDefault(row.getBoardId(), 0L)))
                    .interested(interestedBoardIds.contains(row.getBoardId()))
                    .createdAt(row.getCreatedAt())
                    .build();
        }).toList();

        return new PageImpl<>(boardItems, pageable, rawPage.getTotalElements());
    }

    @Override
    @Transactional
    public BoardDto.Response likeBoard(Long boardId, Long memberId) {
        RoommateBoard roommateBoard = roommateBoardRepository.findByIdForUpdate(boardId)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));

        Long validatedMemberId = new MemberExistsQueryEvent(memberId).publish(eventPublisher);

        roommateBoardInterestService.toggle(validatedMemberId, roommateBoard);

        return new BoardDto.Response(LocalDateTime.now());
    }

    @Override
    @Transactional
    public BoardDto.Response deleteBoard(Long boardId, Long memberId) {

        RoommateBoard roommateBoard = roommateBoardRepository.findById(boardId)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));

        if (!memberId.equals(roommateBoard.getMemberId())) {
            throw new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_FORBIDDEN);
        }

        roommateBoard.softDelete();
        roommateBoardRepository.save(roommateBoard);
        return new Response(LocalDateTime.now());
    }

    @Override
    @Transactional
    public ReportDto.Response reportBoard(ReportDto.Request request, Long boardId, Long memberId) {

        RoommateBoard roommateBoard = roommateBoardRepository.findById(boardId)
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));

        Long validatedMemberId = new MemberExistsQueryEvent(memberId).publish(eventPublisher);

        new BoardReportRequestedEvent(roommateBoard.getId(), validatedMemberId, request.getContents()).publish(eventPublisher);

        return new ReportDto.Response(LocalDateTime.now());
    }

    @Override
    public List<BoBoardListDto.Response.BoardInfo> findBackOfficeBoardList(Pageable pageable, BoBoardListDto.Request request) {
        return roommateBoardQueryService.findBackOfficeBoardList(pageable, request);
    }

    @Override
    public BoBoardDetailDto.Response findBackOffcieBoard(Long id) {
        return roommateBoardQueryService.findBackOffcieBoard(id);
    }

    @Transactional
    @Override
    public RoommateBoard deleteBackOfficeBoard(Long id, String rejectReason) {
        RoommateBoard roommateBoard = roommateBoardRepository.findById(id).orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));
        roommateBoard.softDelete(rejectReason);

        new BoardModerationAlarmEvent(roommateBoard.getMemberId(),
                BoardAlarmTemplate.DELETE_BOARD.formatTitle(), BoardAlarmTemplate.DELETE_BOARD.formatContents(rejectReason),
                BoardAlarmTemplate.DELETE_BOARD.formatDeepLink(), BoardAlarmTemplate.DELETE_BOARD.name())
                .publish(eventPublisher);

        return roommateBoard;
    }

    @Transactional
    @Override
    public RoommateBoard recoverDeleteBoard(Long id) {
        RoommateBoard roommateBoard = roommateBoardRepository.findById(id).orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND));
        roommateBoard.recoverDelete();

        new BoardModerationAlarmEvent(roommateBoard.getMemberId(),
                BoardAlarmTemplate.RECOVER_BOARD.formatTitle(), BoardAlarmTemplate.RECOVER_BOARD.formatContents(),
                BoardAlarmTemplate.RECOVER_BOARD.formatDeepLink(roommateBoard.getId()), BoardAlarmTemplate.RECOVER_BOARD.name())
                .publish(eventPublisher);

        return roommateBoard;
    }

    private List<MemberAuthenticationRow> findAuthentications(List<Long> memberIds) {
        MemberAuthenticationsQueryEvent event = new MemberAuthenticationsQueryEvent(memberIds);
        eventPublisher.publishEvent(event);
        return event.getResult();
    }

    private List<AuthenticationType> findAuthenticationTypes(Long memberId) {
        MemberAuthenticationTypesQueryEvent event = new MemberAuthenticationTypesQueryEvent(memberId);
        eventPublisher.publishEvent(event);
        return event.getResult();
    }
}
