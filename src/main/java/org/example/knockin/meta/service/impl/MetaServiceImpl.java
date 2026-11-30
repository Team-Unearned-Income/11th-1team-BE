package org.example.knockin.meta.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.dto.MetaRegionsDto;
import org.example.knockin.meta.dto.PopularSearchDto;
import org.example.knockin.meta.dto.PresignedUrlDto;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetaServiceImpl {
    private final RegionServiceImpl regionService;
    private final SearchServiceImpl searchService;
    private final FileService fileService;

    public Optional<Region> findByRegionId(Long id) {
        return regionService.findById(id);
    }

    public List<Region> findByRegions(List<Long> regions) {
        return regionService.findByRegions(regions);
    }

    public List<Region> findByRegionAndChild(List<Long> regionIds) {
        return regionService.findByIdInWithChild(regionIds);
    }

    public PopularSearchDto.Response findPopSearch() {
        List<PopularSearchDto.Response.RankItem> rankItems = searchService.findPopSearch();
        IntStream.range(0, rankItems.size()).forEach(i -> rankItems.get(i).setId(i + 1L));
        return PopularSearchDto.Response.builder().rank(rankItems).build();
    }

    public MetaRegionsDto.Response findRegions() {
        return MetaRegionsDto.Response.builder()
                .region(regionService.findAll().stream().map(item ->
                        MetaRegionsDto.Response.RegionItem.builder().id(item.getId()).name(item.getName()).parentId(item.getParent() != null ? item.getParent().getId() : null).build()).toList())
                .build();
    }

    public PresignedUrlDto.Response presignedUploadUrl(PresignedUrlDto.Request request, Long memberId) {
        return fileService.presignedUploadUrl(request, memberId);
    }
}
