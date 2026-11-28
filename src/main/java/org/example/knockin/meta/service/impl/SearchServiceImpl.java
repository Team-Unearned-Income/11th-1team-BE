package org.example.knockin.meta.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.dto.PopularSearchDto;
import org.example.knockin.meta.entity.Search;
import org.example.knockin.meta.repository.SearchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl {
    private final SearchRepository searchRepository;

    public List<PopularSearchDto.Response.RankItem> findPopSearch() {
        return searchRepository.findPopSearch();
    }

    @Transactional
    public Search save(Long memberId, String keyword) {
        Search search = Search.builder()
                .memberId(memberId)
                .keyword(keyword.trim())
                .build();

        return searchRepository.save(search);
    }
}
