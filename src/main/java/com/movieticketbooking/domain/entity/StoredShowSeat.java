package com.movieticketbooking.domain.entity;

import com.movieticketbooking.domain.enums.ShowSeatStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "show_seats", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"show_id", "seat_id"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoredShowSeat {

    @Id
    @Column(name = "show_seat_id", nullable = false, unique = true, length = 36)
    private String showSeatID;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id", nullable = false)
    private StoredShow show;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private StoredSeat seat;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ShowSeatStatus status = ShowSeatStatus.AVAILABLE;

    @Column(name = "held_by_booking_id", length = 36)
    private String heldByBookingID;

    @Column(name = "hold_expires_at")
    private LocalDateTime holdExpiresAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
