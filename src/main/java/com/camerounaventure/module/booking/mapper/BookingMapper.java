package com.camerounaventure.module.booking.mapper;

import com.camerounaventure.module.booking.dto.response.BookingResponse;
import com.camerounaventure.module.booking.dto.response.BookingSummaryResponse;
import com.camerounaventure.module.booking.entity.Booking;
import com.camerounaventure.module.circuit.mapper.CircuitMapper;
import com.camerounaventure.module.departure.mapper.DepartureDateMapper;
import com.camerounaventure.module.participant.mapper.ParticipantMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DepartureDateMapper.class, CircuitMapper.class, ParticipantMapper.class})
public interface BookingMapper {

    @Mapping(target = "departureDate", source = "departureDate")
    @Mapping(target = "circuit", source = "departureDate.circuit")
    @Mapping(target = "payments", expression = "java(java.util.Collections.emptyList())")
    BookingResponse toResponse(Booking booking);

    @Mapping(target = "circuitTitle", source = "departureDate.circuit.title")
    @Mapping(target = "departureDate", source = "departureDate.departureDate")
    @Mapping(target = "participantsCount",
             expression = "java(booking.getParticipants() != null ? booking.getParticipants().size() : 0)")
    BookingSummaryResponse toSummaryResponse(Booking booking);
}
