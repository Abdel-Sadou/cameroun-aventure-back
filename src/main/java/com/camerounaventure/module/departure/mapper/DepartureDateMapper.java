package com.camerounaventure.module.departure.mapper;

import com.camerounaventure.module.departure.dto.response.DepartureDateResponse;
import com.camerounaventure.module.departure.entity.DepartureDate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartureDateMapper {

    @Mapping(source = "circuit.id", target = "circuitId")
    @Mapping(source = "circuit.title", target = "circuitTitle")
    @Mapping(source = "guide.id", target = "guideId")
    @Mapping(source = "guide.firstName", target = "guideFirstName")
    @Mapping(source = "guide.lastName", target = "guideLastName")
    DepartureDateResponse toResponse(DepartureDate departureDate);
}
