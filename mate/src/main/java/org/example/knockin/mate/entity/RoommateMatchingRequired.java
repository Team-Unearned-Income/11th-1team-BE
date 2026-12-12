package org.example.knockin.mate.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.knockin.global.entity.BaseEntity;


@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "roommate_matching_required")
public class RoommateMatchingRequired extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "requester_id", nullable = false)
    private Long requesterId;

    @Column(name = "requestee_id", nullable = false)
    private Long requesteeId;

    @Column(name = "chatting_room_id", nullable = false)
    private Long chattingRoomId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RoommateRequiredStatus status;

    public boolean isRequester(Long requesterId) {
        return this.requesterId.equals(requesterId);
    }

    public boolean isRequestee(Long requesteeId) {
        return this.requesteeId.equals(requesteeId);
    }

    public boolean isPending() {
        return this.status.equals(RoommateRequiredStatus.PENDING);
    }

    public void accept() {
        this.status = RoommateRequiredStatus.ACCEPTED;
    }

    public void reject() {
        this.status = RoommateRequiredStatus.REJECTED;
    }

    public void cancel() {
        this.status = RoommateRequiredStatus.CANCELED;
    }

    public void expire() {
        this.status = RoommateRequiredStatus.EXPIRED;
    }
}
