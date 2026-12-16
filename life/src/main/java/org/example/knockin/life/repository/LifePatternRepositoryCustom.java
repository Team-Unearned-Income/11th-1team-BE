package org.example.knockin.life.repository;

import org.example.knockin.life.dto.BoLifeStylePatternListDto;
import org.example.knockin.life.repository.row.LifeStylePatternQueryRow;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LifePatternRepositoryCustom {
    List<LifeStylePatternQueryRow> findLifeStylePatterns();
    List<BoLifeStylePatternListDto.Response.PatternItem> findLifeStylePatternList(Pageable pageable);
    List<LifeStylePatternQueryRow> findLifeStylePattern(Long patternId);
}
