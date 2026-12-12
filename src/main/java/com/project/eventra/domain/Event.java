package com.project.eventra.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@jakarta.persistence.EntityListeners(org.springframework.data.jpa.domain.support.AuditingEntityListener.class)
@Table(name="event")
@EntityListeners(AuditingEntityListener.class)
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
@lombok.Getter
@lombok.Setter
@lombok.Builder
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="id", updatable=false, nullable = false)
    private UUID id;

    @Column(name="name", nullable = false)
    private String name;

    @Column(name="venue", nullable = false)
    private String venue;

    @Column(name="event_start")
    private LocalDateTime eventStart;

    @Column(name="event_end")
    private LocalDateTime eventEnd;

    @Column(name="sales_start")
    private LocalDateTime salesStart;

    @Column(name="sales_end")
    private LocalDateTime salesEnd;

    @CreatedDate
    @Column(name="created_at")
    private LocalDateTime createdAt;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(id, event.id) && Objects.equals(name, event.name) && Objects.equals(venue, event.venue) && Objects.equals(eventStart, event.eventStart) && Objects.equals(eventEnd, event.eventEnd) && Objects.equals(salesStart, event.salesStart) && Objects.equals(salesEnd, event.salesEnd) && Objects.equals(createdAt, event.createdAt) && Objects.equals(updatedAt, event.updatedAt) && status == event.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, venue, eventStart, eventEnd, salesStart, salesEnd, createdAt, updatedAt, status);
    }

    @LastModifiedDate
    @Column(name="updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private EventStatusEnum status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="organizer_id")
    private User organizer;

    @ManyToMany(mappedBy = "attendingEvent")
    @lombok.Builder.Default
    private List<User> attendee = new ArrayList<>();

    @ManyToMany(mappedBy = "staffingEvent")
    @lombok.Builder.Default
    private List<User> staff = new ArrayList<>();

    @OneToMany(mappedBy="event", cascade = CascadeType.ALL)
    @lombok.Builder.Default
    private List<TicketType> ticketTypes = new ArrayList<>();

    
}
