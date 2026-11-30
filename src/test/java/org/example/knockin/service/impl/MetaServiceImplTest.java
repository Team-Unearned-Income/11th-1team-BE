package org.example.knockin.service.impl;
 
import org.example.knockin.meta.service.impl.MetaServiceImpl;
import org.example.knockin.meta.dto.MetaRegionsDto;
import org.example.knockin.meta.dto.PopularSearchDto;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.service.impl.RegionServiceImpl;
import org.example.knockin.meta.service.impl.SearchServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
 
import java.util.List;
import java.util.Optional;
 
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
 
@ExtendWith(MockitoExtension.class)
class MetaServiceImplTest {
 
    @Mock private RegionServiceImpl regionService;
    @Mock private SearchServiceImpl searchService;
 
    @InjectMocks
    private MetaServiceImpl metaService;
 
    @Test
    @DisplayName("인기 검색어 조회 테스트")
    void findPopSearchTest() {
        PopularSearchDto.Response.RankItem rankItem = PopularSearchDto.Response.RankItem.builder().keyword("키워드").build();
        given(searchService.findPopSearch()).willReturn(List.of(rankItem));
 
        PopularSearchDto.Response result = metaService.findPopSearch();
 
        assertThat(result.getRank()).hasSize(1);
        assertThat(result.getRank().get(0).getId()).isEqualTo(1L);
        assertThat(result.getRank().get(0).getKeyword()).isEqualTo("키워드");
    }
 
    @Test
    @DisplayName("지역 메타데이터 조회 테스트")
    void findRegionsTest() {
        Region region = mock(Region.class);
        Region parent = mock(Region.class);
        given(region.getId()).willReturn(1L);
        given(region.getName()).willReturn("서울");
        given(region.getParent()).willReturn(parent);
        given(parent.getId()).willReturn(0L);
        given(regionService.findAll()).willReturn(List.of(region));
 
        MetaRegionsDto.Response result = metaService.findRegions();
 
        assertThat(result.getRegion()).hasSize(1);
        assertThat(result.getRegion().get(0).getName()).isEqualTo("서울");
    }
 
    @Test
    @DisplayName("ID로 지역 찾기 테스트")
    void findByRegionIdTest() {
        Region region = mock(Region.class);
        given(regionService.findById(1L)).willReturn(Optional.of(region));
 
        Optional<Region> result = metaService.findByRegionId(1L);
 
        assertThat(result).isPresent();
    }
 
}