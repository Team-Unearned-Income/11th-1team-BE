package org.example.knockin.meta.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.knockin.meta.dto.FaqModifyDto;
import org.example.knockin.member.entity.Member;
import org.example.knockin.global.entity.BaseEntity;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "faq")
public class Faq extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, length = 50)
    private String title;

    @Column(nullable = false, length = 500)
    private String contents;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Builder.Default
    @ColumnDefault(value = "false")
    private Boolean isDeleted = false;

    @Column(name = "sort", nullable = false)
    private Integer sort;

    public void modifyFaq(FaqModifyDto.Request request, Long memberId) {
        this.title = request.getTitle();
        this.contents = request.getContents();
        this.sort = request.getSort();
        this.memberId = memberId;
    }

    public void deleteFaq(Long memberId) {
        this.isDeleted = true;
        this.memberId = memberId;
    }
}
