package org.example.knockin.life.event;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.life.dto.BoLifeStylePatternDetailDto;
import org.example.knockin.life.dto.BoLifeStylePatternDto;
import org.example.knockin.life.dto.BoLifeStylePatternListDto;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public final class LifeBackOfficeEvents {
    private LifeBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class SaveLifeStylePattern extends SynchronousQueryEvent<BoLifeStylePatternDto.Response> {
        private final BoLifeStylePatternDto.Request request;
        private final MultipartFile file;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindLifeStylePatternList extends SynchronousQueryEvent<BoLifeStylePatternListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindLifeStylePattern extends SynchronousQueryEvent<Optional<BoLifeStylePatternDetailDto.Response>> {
        private final Long patternId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyLifeStylePattern extends SynchronousQueryEvent<BoLifeStylePatternDto.Response> {
        private final BoLifeStylePatternDto.Request request;
        private final Long patternId;
        private final MultipartFile file;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteLifeStylePattern extends SynchronousQueryEvent<BoLifeStylePatternDto.Response> {
        private final Long patternId;
    }
}
