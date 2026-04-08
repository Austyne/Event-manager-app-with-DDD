package com.campus.eventmanager.catalog.attendee.domain.model;

import com.campus.eventmanager.catalog.attendee.domain.enums.AttendeeStatus;
import com.campus.eventmanager.catalog.attendee.domain.model.valueobj.AttendeeId;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Attendee {

    @EqualsAndHashCode.Include
    private AttendeeId id;

    private UserId userId;

    private OrganizerId organizerId;

    private AttendeeStatus status;

    public Attendee(UserId userId, OrganizerId organizerId) {
        this.userId = userId;
        this.organizerId = organizerId;
        this.status = AttendeeStatus.CONFIRMED;
    }
}
