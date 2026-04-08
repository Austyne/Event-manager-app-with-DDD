package com.campus.eventmanager.catalog.event.application.commands;



import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;

public record DeleteEventCommand(EventId eventId) {
}
   
