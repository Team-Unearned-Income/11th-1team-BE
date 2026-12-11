package org.example.knockin.life;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.life.dto.BoLifeStylePatternDto;
import org.example.knockin.life.entity.LifePattern;
import org.example.knockin.life.entity.LifePatternFile;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.life.entity.LifePatternType;
import org.example.knockin.life.repository.LifePatternFileRepository;
import org.example.knockin.life.repository.LifePatternInformationRepository;
import org.example.knockin.life.repository.LifePatternRepository;
import org.example.knockin.life.service.impl.LifeBackOfficeService;
import org.example.knockin.life.service.impl.LifeStyleServiceImpl;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.service.FileUploadService;
import org.example.knockin.support.IsolatedExternalServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
class LifeBackOfficeTransactionIntegrationTest {

    @Autowired private LifeBackOfficeService service;
    @Autowired private LifeStyleServiceImpl lifeStyleService;
    @Autowired private LifePatternRepository patterns;
    @Autowired private LifePatternInformationRepository details;
    @Autowired private LifePatternFileRepository patternFiles;
    @Autowired private FileRepository files;
    @MockitoBean private FileUploadService fileUploadService;

    @Test
    void rollsBackPatternAndDetailsWhenUploadFails() throws IOException {
        when(fileUploadService.uploadImage(any())).thenThrow(new IOException("upload failed"));
        long patternCount = patterns.count();
        long detailCount = details.count();

        assertThatThrownBy(() -> service.saveLifeStylePattern(request("new"), image()))
                .isInstanceOf(BusinessException.class);

        assertThat(patterns.count()).isEqualTo(patternCount);
        assertThat(details.count()).isEqualTo(detailCount);
    }

    @Test
    void rollsBackPatternAndDetailChangesWhenUploadFails() throws IOException {
        Long id = lifeStyleService.saveLifePatternLogic(request("original"));
        when(fileUploadService.uploadImage(any())).thenThrow(new IOException("upload failed"));

        assertThatThrownBy(() -> service.modifyLifeStylePattern(request("changed"), id, image()))
                .isInstanceOf(BusinessException.class);

        LifePattern pattern = patterns.findById(id).orElseThrow();
        assertThat(pattern.getName()).isEqualTo("original");
        assertThat(details.findByLifePattern(pattern)).extracting(LifePatternInformation::getDescription)
                .containsExactly("original");
    }

    @Test
    void persistsPatternAndExistingFileReplacementTogether() throws IOException {
        Long id = lifeStyleService.saveLifePatternLogic(request("original"));
        LifePattern pattern = patterns.findById(id).orElseThrow();
        LifePatternFile link = patternFiles.save(LifePatternFile.builder()
                .lifePattern(pattern).fileId(-1L).build());
        when(fileUploadService.uploadImage(any())).thenReturn("replacement.png");

        service.modifyLifeStylePattern(request("changed"), id, image());

        assertThat(patterns.findById(id).orElseThrow().getName()).isEqualTo("changed");
        assertThat(details.findByLifePattern(pattern)).extracting(LifePatternInformation::getDescription)
                .containsExactly("changed");
        Long fileId = patternFiles.findById(link.getId()).orElseThrow().getFileId();
        assertThat(fileId).isNotEqualTo(-1L);
        assertThat(files.existsById(fileId)).isTrue();
    }

    private BoLifeStylePatternDto.Request request(String name) {
        return new BoLifeStylePatternDto.Request(name, LifePatternType.BOOLEAN, 1,
                "pattern description", "preference description", List.of(
                        BoLifeStylePatternDto.Request.DetailItem.builder()
                                .values("true").description(name).build()));
    }

    private MockMultipartFile image() {
        return new MockMultipartFile("file", "image.png", "image/png", new byte[] {1});
    }
}
