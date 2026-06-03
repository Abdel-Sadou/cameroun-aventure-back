package com.camerounaventure.module.circuit.mapper;

import com.camerounaventure.module.circuit.dto.response.CircuitResponse;
import com.camerounaventure.module.circuit.dto.response.CircuitSummaryResponse;
import com.camerounaventure.module.circuit.dto.response.ItineraryDayResponse;
import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.module.circuit.entity.ItineraryDay;
import com.camerounaventure.module.destination.mapper.DestinationMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DestinationMapper.class})
public interface CircuitMapper {

    @Mapping(target = "averageRating", expression = "java(0.0)")
    @Mapping(target = "reviewCount", expression = "java(0)")
    CircuitResponse toResponse(Circuit circuit);

    @Mapping(target = "averageRating", expression = "java(0.0)")
    @Mapping(target = "reviewCount", expression = "java(0)")
    CircuitSummaryResponse toSummaryResponse(Circuit circuit);

    ItineraryDayResponse toDayResponse(ItineraryDay day);
}
