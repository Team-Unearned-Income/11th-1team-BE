package org.example.knockin.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.example.knockin.meta.dto.BoNoticeDto;
import org.example.knockin.global.entity.BaseEntity;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "notification")
public class Notification extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "title", length = 50)
    private String title;

    @Column(name = "contents", columnDefinition = "TEXT")
    private String contents;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    public void modifyNotification(BoNoticeDto.Request request, Long memberId) {
        this.title = request.getTitle();
        this.contents = request.getContents();
        this.memberId = memberId;
    }

    public void deleteNotification(Long memberId) {
        this.memberId = memberId;
        this.isDeleted = true;
    }
}
