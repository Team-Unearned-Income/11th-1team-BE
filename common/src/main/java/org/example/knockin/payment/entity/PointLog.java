package org.example.knockin.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.knockin.global.entity.CreatedAtEntity;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "point_log")
public class PointLog extends CreatedAtEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Long points;

    @Column(length = 50)
    private String reason;

    @Enumerated(EnumType.STRING)
    private VarianceType variance;

    @Column(name = "member_id", nullable = false)
    private Long memberId;
}
