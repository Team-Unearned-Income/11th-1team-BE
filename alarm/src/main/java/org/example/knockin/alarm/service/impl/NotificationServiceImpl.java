package org.example.knockin.alarm.service.impl;

import org.example.knockin.meta.dto.BoNoticeDto;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.dto.BoNoticeDetailDto;
import org.example.knockin.meta.dto.BoNoticeListDto;
import org.example.knockin.meta.dto.NoticeDetailDto;
import org.example.knockin.meta.dto.NoticeListDto;
import org.example.knockin.alarm.entity.Notification;
import org.example.knockin.alarm.repository.NotificationRepository;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl {
    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Notification saveNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Transactional
    public BoNoticeDto.Response saveNotice(BoNoticeDto.Request request, Long memberId) {
        saveNotification(Notification.builder().memberId(memberId).title(request.getTitle())
                .contents(request.getContents()).build());
        return BoNoticeDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoNoticeDto.Response modifyNotice(Long id, BoNoticeDto.Request request, Long memberId) {
        findNotificationById(id).modifyNotification(request, memberId);
        return BoNoticeDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoNoticeDto.Response deleteNotice(Long id, Long memberId) {
        findNotificationById(id).deleteNotification(memberId);
        return BoNoticeDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoNoticeListDto.Response findNoticeListForBackOffice(Pageable pageable) {
        return BoNoticeListDto.Response.builder().notices(findBoNotificationList(pageable)).build();
    }

    public List<BoNoticeListDto.Response.NoticeItem> findBoNotificationList(Pageable pageable) {
        List<BoNoticeListDto.Response.NoticeItem> rows = notificationRepository.findBoNotificationsByIsDeleted(false, pageable);
        Map<Long, Long> writers = writerIds(rows.stream().map(BoNoticeListDto.Response.NoticeItem::getId).toList());
        Map<Long, String> names = memberNames(List.copyOf(writers.values()));
        rows.forEach(row -> row.setWriter(names.get(writers.get(row.getId()))));
        return rows;
    }

    public List<NoticeListDto.Response.NoticeItem> findNotificationList(Pageable pageable) {
        List<NoticeListDto.Response.NoticeItem> rows = notificationRepository.findNotificationsByIsDeleted(false, pageable);
        Map<Long, Long> writers = writerIds(rows.stream().map(NoticeListDto.Response.NoticeItem::getId).toList());
        Map<Long, String> names = memberNames(List.copyOf(writers.values()));
        rows.forEach(row -> row.setWriter(names.get(writers.get(row.getId()))));
        return rows;
    }

    public Notification findNotificationById(Long id) {
        return notificationRepository.findByIdAndIsDeleted(id, false);
    }

    public BoNoticeDetailDto.Response findBoNotification(Long id) {
        BoNoticeDetailDto.Response.NoticeDetail detail = notificationRepository.findBoNotificationByIsDeleted(false, id);
        if (detail != null) detail.setWriter(writerName(id));
        return BoNoticeDetailDto.Response.builder().notice(detail).build();
    }

    public NoticeDetailDto.Response findNotification(Long id) {
        NoticeDetailDto.Response.NoticeDetail detail = notificationRepository.findNotificationByIsDeleted(false, id);
        if (detail != null) detail.setWriter(writerName(id));
        return NoticeDetailDto.Response.builder().notice(detail).build();
    }

    public NoticeListDto.Response findNoticeList(Pageable pageable) {
        return NoticeListDto.Response.builder().notices(findNotificationList(pageable)).build();
    }

    private String writerName(Long noticeId) {
        Long memberId = notificationRepository.findById(noticeId).orElseThrow().getMemberId();
        return memberNames(List.of(memberId)).get(memberId);
    }

    private Map<Long, Long> writerIds(List<Long> noticeIds) {
        return notificationRepository.findAllById(noticeIds).stream()
                .collect(Collectors.toMap(Notification::getId, Notification::getMemberId));
    }

    private Map<Long, String> memberNames(List<Long> memberIds) {
        if (memberIds.isEmpty()) return Map.of();
        return new MemberNamesQueryEvent(memberIds.stream().distinct().toList()).publish(eventPublisher).stream()
                .filter(row -> row.name() != null)
                .collect(Collectors.toMap(MemberWithNameRow::id, MemberWithNameRow::name, (first, ignored) -> first));
    }
}
