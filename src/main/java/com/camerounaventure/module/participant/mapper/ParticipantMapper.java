package com.camerounaventure.module.participant.mapper;

import com.camerounaventure.module.participant.dto.response.ParticipantResponse;
import com.camerounaventure.module.participant.entity.Participant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ParticipantMapper {
    ParticipantResponse toResponse(Participant participant);
}
