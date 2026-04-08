package com.campus.eventmanager.catalog.booking.presentation.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.DeleteBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.UpdateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.dto.BookingDetailsResponse;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.dto.UpdateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingCommandService;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingQueryService;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.booking.presentation.dto.CreateBookingRequest;
import com.campus.eventmanager.catalog.booking.presentation.dto.UpdateBookingRequest;
import com.campus.eventmanager.catalog.booking.presentation.mapper.BookingRestMapper;
import com.campus.eventmanager.catalog.room.application.commands.DeleteRoomCommand;
import com.campus.eventmanager.catalog.room.presentation.mapper.RoomRestMapper;

@RequestMapping("/api/booking")
@RestController
public class BookingController {

    private final BookingQueryService bookingQueryService;
    private final BookingCommandService bookingCommandService;
    private final BookingRestMapper bookingRestMapper;


    public BookingController(
            BookingQueryService bookingQueryService,
            BookingCommandService bookingCommandService,            
            BookingRestMapper bookingRestMapper) {
        this.bookingRestMapper = bookingRestMapper;
        this.bookingCommandService = bookingCommandService;
        this.bookingQueryService = bookingQueryService;
    } 

    @GetMapping
    public ResponseEntity<List<BookingDetailsResponse>> getAllBookings(){

        List<BookingDetailsResponse> response = bookingQueryService.getAllBookings();

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDetailsResponse> getBookingById(@PathVariable UUID id){

        BookingDetailsResponse response = bookingQueryService.getBookingById(new BookingId(id));

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(response);
    }

    @PostMapping
    public ResponseEntity<CreateBookingResponse> createBooking(
            @RequestBody CreateBookingRequest request
    ){
        CreateBookingCommand command = bookingRestMapper
                .toCommand(request);

        CreateBookingResponse response = bookingCommandService
                .createBooking(command);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @PutMapping
    public ResponseEntity<UpdateBookingResponse> updateBooking(
            @RequestBody UpdateBookingRequest request
            ){
        UpdateBookingCommand command = bookingRestMapper.toCommand(request);

        UpdateBookingResponse response = bookingCommandService.updateBooking(command);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @DeleteMapping("/{id}")
    public void deleteBooking(@PathVariable UUID id){
        DeleteBookingCommand command = bookingRestMapper.toCommand(id);
        bookingCommandService.deleteBooking(command);
    }
}
