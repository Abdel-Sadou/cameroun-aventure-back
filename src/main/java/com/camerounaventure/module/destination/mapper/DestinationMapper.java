package com.camerounaventure.module.destination.mapper;

import com.camerounaventure.module.destination.dto.response.DestinationResponse;
import com.camerounaventure.module.destination.dto.response.DestinationSummaryResponse;
import com.camerounaventure.module.destination.entity.Destination;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DestinationMapper {

    @Mapping(target = "circuitsCount", ignore = true)
    DestinationResponse toResponse(Destination destination);

    @Mapping(target = "circuitsCount", ignore = true)
    DestinationSummaryResponse toSummaryResponse(Destination destination);
}
