package org.example.knockin.life.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.BoLifeStylePatternDetailDto;
import org.example.knockin.life.dto.BoLifeStylePatternDto;
import org.example.knockin.life.dto.BoLifeStylePatternListDto;
import org.example.knockin.life.dto.MetaLifestylePatternsDto;
import org.example.knockin.life.dto.MetaLifestylePatternsDto.Response.PatternItem;
import org.example.knockin.life.entity.LifePattern;
import org.example.knockin.life.entity.LifePatternFile;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.LifePatternErrorCode;
import org.example.knockin.life.repository.LifePatternFileRepository;
import org.example.knockin.life.repository.LifePatternInformationRepository;
import org.example.knockin.life.repository.LifePatternRepository;
import org.example.knockin.life.repository.row.LifeStylePatternQueryRow;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LifeStyleServiceImpl {
    private final LifePatternRepository lifePatternRepository;
    private final LifePatternFileRepository lifePatternFileRepository;
    private final LifePatternInformationRepository lifePatternInformationRepository;
    private final LifeFileImageQueryService lifeFileImageQueryService;

    @Transactional
    public Long saveLifePatternLogic(BoLifeStylePatternDto.Request request) {

        LifePattern lifePattern = LifePattern.builder()
                .name(request.getName())
                .lifePatternDescription(request.getLifePatternDescription())
                .preferenceDescription(request.getPreferenceDescription())
                .dtype(request.getType())
                .sort(request.getSort())
                .build();

        lifePatternRepository.save(lifePattern);

         request.getDetails()
                .forEach(detailItem -> saveLifePatternInformation(lifePattern, detailItem.getValues(), detailItem.getDescription()));

        return lifePattern.getId();
    }

    public void saveLifePatternFile(Long lifePatternId, Long fileId) {
        LifePattern lifeStyle = findLifeStyle(lifePatternId);
        LifePatternFile lifePatternFile = LifePatternFile.builder().lifePattern(lifeStyle).fileId(fileId).build();
        lifePatternFileRepository.save(lifePatternFile);
    }

    public LifePatternInformation saveLifePatternInformation(LifePattern lifePattern, String values, String description) {
        LifePatternInformation lifePatternInformation = LifePatternInformation.builder()
                .lifePattern(lifePattern)
                .dvalue(values)
                .description(description)
                .build();
        return lifePatternInformationRepository.save(lifePatternInformation);
    }

    @Transactional
    public void modifyLifePattern(BoLifeStylePatternDto.Request request, Long patternId) {
        LifePattern lifePattern = findLifeStyle(patternId);
        List<LifePatternInformation> existingList = findLifeInformationByPattern(lifePattern);
        List<BoLifeStylePatternDto.Request.DetailItem> details = request.getDetails();

        if (details != null) {
            int existingSize = existingList.size();
            int detailSize = details.size();

            for (int i = 0; i < detailSize; i++) {
                BoLifeStylePatternDto.Request.DetailItem detail = details.get(i);
                if (i < existingSize) {
                    LifePatternInformation existing = existingList.get(i);
                    existing.modifyLifePatternInformation(detail.getValues(), detail.getDescription());
                } else {
                    saveLifePatternInformation(lifePattern, detail.getValues(), detail.getDescription());
                }
            }

            if (existingSize > detailSize) {
                existingList.subList(detailSize, existingSize).forEach(this::deleteLifeInformation);
            }
        }

        lifePattern.modifyLifePattern(request.getName(), request.getType(), request.getSort(), request.getLifePatternDescription(), request.getPreferenceDescription());
    }

    @Transactional
    public List<LifePatternInformation> saveLifePatternInformation(List<LifePatternInformation> lifePatternInformation) {
        return lifePatternInformationRepository.saveAll(lifePatternInformation);
    }

    @Transactional
    public LifePatternInformation saveLifeInformation(LifePatternInformation lifePatternInformation) {
        return lifePatternInformationRepository.save(lifePatternInformation);
    }

    @Transactional
    public LifePattern deleteLifePattern(Long patternId) {
        LifePattern lifePattern = lifePatternRepository.findById(patternId).orElseThrow(() -> new BusinessException(LifePatternErrorCode.LIFE_PATTERN_NOT_FOUNT));
        lifePattern.deleteLifePattern();
        return lifePattern;
    }

    @Transactional
    public void deleteLifeInformationByPattern(LifePattern lifePattern) {
        lifePatternInformationRepository.deleteByLifePattern(lifePattern);
    }

    public List<LifePatternInformation> findLifeInformationByPattern(LifePattern lifePattern) {
        return lifePatternInformationRepository.findByLifePattern(lifePattern);
    }

    @Transactional
    public void deleteLifeInformation(LifePatternInformation lifePatternInformation) {
        lifePatternInformationRepository.delete(lifePatternInformation);
    }

    public BoLifeStylePatternListDto.Response findLifeStylePatternList(Pageable pageable) {
        List<BoLifeStylePatternListDto.Response.PatternItem> patternItemList = lifePatternRepository.findLifeStylePatternList(pageable);
        return BoLifeStylePatternListDto.Response.builder().patterns(patternItemList).build();
    }

    public BoLifeStylePatternDetailDto.Response findLifeStylePattern(Long patternId) {
        List<LifeStylePatternQueryRow> rows = lifePatternRepository.findLifeStylePattern(patternId);
        if (rows.isEmpty()) {
            return null;
        }
        LifeStylePatternQueryRow firstRow = rows.getFirst();
        List<BoLifeStylePatternDetailDto.Response.DetailItem> details = rows.stream()
                .filter(row -> row.detailId() != null)
                .map(row -> BoLifeStylePatternDetailDto.Response.DetailItem.builder()
                        .values(row.detailValue()).description(row.detailDescription()).build())
                .toList();
        return BoLifeStylePatternDetailDto.Response.builder()
                .id(firstRow.id()).name(firstRow.name()).sort(firstRow.sort()).type(firstRow.type())
                .lifePatternDescription(firstRow.lifePatternDescription())
                .preferenceDescription(firstRow.preferenceDescription())
                .image(resolveImage(firstRow.imageFileId())).details(details).build();
    }

    public LifePattern findLifeStyle(Long patternId) {
        return lifePatternRepository.findById(patternId).orElseThrow(() -> new BusinessException(LifePatternErrorCode.LIFE_PATTERN_NOT_FOUNT));
    }

    public boolean existsByLifePatternId(Long lifePatternId) {
        return lifePatternFileRepository.existsByLifePatternId(lifePatternId);
    }

    public void modifyLifePatternFile(Long lifePatternId, Long fileId) {
        LifePatternFile lifePatternFile = lifePatternFileRepository.findOneByLifePatternId(lifePatternId)
                .orElseThrow(() -> new BusinessException(LifePatternErrorCode.LIFE_PATTERN_FILE_NOT_FOUND));
        lifePatternFile.modifyFileId(fileId);
    }

    public List<LifePattern> findAllById(List<Long> lifeStyles) {
        if (lifeStyles == null || lifeStyles.isEmpty()) {
            return Collections.emptyList();
        }
        return lifePatternRepository.findAllById(lifeStyles);
    }

    public List<LifePatternInformation> findLifePatternInformationByIds(List<Long> lifeStyles) {
        if (lifeStyles == null || lifeStyles.isEmpty()) {
            return Collections.emptyList();
        }
        return lifePatternInformationRepository.findByLifeStyles(lifeStyles);
    }

    public MetaLifestylePatternsDto.Response findLifeStylePatterns() {
        List<LifeStylePatternQueryRow> rows = lifePatternRepository.findLifeStylePatterns();
        Map<Long, PatternItem> patternItems = new LinkedHashMap<>();
        Map<Long, Long> patternImageIds = new LinkedHashMap<>();
        rows.forEach(row -> {
            PatternItem item = patternItems.computeIfAbsent(row.id(), ignored -> PatternItem.builder()
                    .id(row.id()).name(row.name()).lifePatternDescription(row.lifePatternDescription())
                    .preferenceDescription(row.preferenceDescription()).type(row.type())
                    .details(new ArrayList<>()).build());
            if (row.imageFileId() != null) {
                patternImageIds.putIfAbsent(row.id(), row.imageFileId());
            }
            if (row.detailId() != null) {
                item.getDetails().add(MetaLifestylePatternsDto.Response.PatternItem.DetailItem.builder()
                        .id(row.detailId()).values(row.detailValue()).description(row.detailDescription()).build());
            }
        });
        List<Long> imageIds = patternImageIds.values().stream().filter(Objects::nonNull).distinct().toList();
        Map<Long, String> images = lifeFileImageQueryService == null || imageIds.isEmpty()
                ? Map.of() : lifeFileImageQueryService.findSavedNames(imageIds, true);
        patternImageIds.forEach((patternId, imageId) -> patternItems.get(patternId).setImage(images.get(imageId)));
        List<PatternItem> lifeStylePatterns = List.copyOf(patternItems.values());
        return MetaLifestylePatternsDto.Response.builder().patterns(lifeStylePatterns).build();
    }

    private String resolveImage(Long fileId) {
        if (fileId == null || lifeFileImageQueryService == null) {
            return null;
        }
        return lifeFileImageQueryService.findSavedNames(List.of(fileId), true).get(fileId);
    }

    public List<LifePatternInformation> findLifePatternInformationAllById(List<Long> lifestyleIds) {
        if (lifestyleIds == null || lifestyleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return lifePatternInformationRepository.findAllById(lifestyleIds);
    }

    public LifePatternInformation findLifePatternInformationById(Long lifestyleId) {
        return lifePatternInformationRepository.findById(lifestyleId).orElse(null);
    }
}
