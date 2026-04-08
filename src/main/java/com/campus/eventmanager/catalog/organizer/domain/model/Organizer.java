package com.campus.eventmanager.catalog.organizer.domain.model;

import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import lombok.*;

@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Organizer {

    @EqualsAndHashCode.Include
    private OrganizerId id;

    private UserId userId;

    public Organizer(UserId userId) {
        this.userId = userId;
    }

}
