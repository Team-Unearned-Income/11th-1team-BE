package org.example.knockin.agreement.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.dto.BoTermsDetailDto;
import org.example.knockin.agreement.dto.BoTermsDto;
import org.example.knockin.agreement.dto.BoTermsListDto;
import org.example.knockin.agreement.dto.BoTypeTermsDto;
import org.example.knockin.agreement.dto.BoTypeTermsListDto;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.springframework.data.domain.Pageable;

public final class AgreementBackOfficeEvents {
    private AgreementBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class SaveTerms extends SynchronousQueryEvent<BoTermsDto.Response> {
        private final BoTermsDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyTerms extends SynchronousQueryEvent<BoTermsDto.Response> {
        private final BoTermsDto.Request request;
        private final Long termsId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindTermsList extends SynchronousQueryEvent<BoTermsListDto.Response> {
        private final Pageable pageable;
        private final BoTermsListDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindTerms extends SynchronousQueryEvent<BoTermsDetailDto.Response> {
        private final Long termsId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteTerms extends SynchronousQueryEvent<BoTermsDto.Response> {
        private final Long termsId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyLastTerms extends SynchronousQueryEvent<BoTermsDto.Response> {
        private final BoTermsDto.Request request;
        private final Long termsId;
    }

    public static final class FindTypeTermsList extends SynchronousQueryEvent<BoTypeTermsListDto.Response> {
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyTermType extends SynchronousQueryEvent<BoTypeTermsDto.Response> {
        private final Long termTypeId;
        private final BoTypeTermsDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class SaveTermType extends SynchronousQueryEvent<BoTypeTermsDto.Response> {
        private final BoTypeTermsDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteTermType extends SynchronousQueryEvent<BoTypeTermsDto.Response> {
        private final Long termTypeId;
    }
}
