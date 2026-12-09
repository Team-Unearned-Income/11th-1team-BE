package org.example.knockin.meta.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.meta.dto.AppVersionListDto;
import org.example.knockin.meta.dto.AppVersionModifyDto;
import org.example.knockin.meta.dto.AppVersionSaveDto;
import org.example.knockin.meta.dto.AuthEmailDeleteDto;
import org.example.knockin.meta.dto.AuthEmailListDto;
import org.example.knockin.meta.dto.AuthEmailModifyDto;
import org.example.knockin.meta.dto.AuthEmailSaveDto;
import org.example.knockin.meta.dto.FaqDeleteDto;
import org.example.knockin.meta.dto.FaqDto;
import org.example.knockin.meta.dto.FaqListDto;
import org.example.knockin.meta.dto.FaqModifyDto;
import org.example.knockin.meta.dto.FaqSaveDto;
import org.springframework.data.domain.Pageable;

public final class MetaBackOfficeEvents {
    private MetaBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class SaveFaq extends SynchronousQueryEvent<FaqSaveDto.Response> {
        private final FaqSaveDto.Request request;
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyFaq extends SynchronousQueryEvent<FaqModifyDto.Response> {
        private final FaqModifyDto.Request request;
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteFaq extends SynchronousQueryEvent<FaqDeleteDto.Response> {
        private final Long id;
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindFaqList extends SynchronousQueryEvent<FaqListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindFaq extends SynchronousQueryEvent<FaqDto.Response> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindAppVersion extends SynchronousQueryEvent<AppVersionListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindAppIosVersion extends SynchronousQueryEvent<AppVersionListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindAppAndroidVersion extends SynchronousQueryEvent<AppVersionListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class SaveAppVersion extends SynchronousQueryEvent<AppVersionSaveDto.Response> {
        private final AppVersionSaveDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyAppVersion extends SynchronousQueryEvent<AppVersionModifyDto.Response> {
        private final AppVersionModifyDto.Request request;
    }

    public static final class FindAuthEmailList extends SynchronousQueryEvent<AuthEmailListDto.Response> {
    }

    @Getter
    @RequiredArgsConstructor
    public static final class SaveAuthEmail extends SynchronousQueryEvent<AuthEmailSaveDto.Response> {
        private final AuthEmailSaveDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyAuthEmail extends SynchronousQueryEvent<AuthEmailModifyDto.Response> {
        private final AuthEmailModifyDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteAuthEmail extends SynchronousQueryEvent<AuthEmailDeleteDto.Response> {
        private final Long id;
    }
}
