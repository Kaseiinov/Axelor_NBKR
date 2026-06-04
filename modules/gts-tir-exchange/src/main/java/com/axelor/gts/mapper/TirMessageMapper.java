package com.axelor.gts.mapper;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.dto.TirMessageDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TirMessageMapper {

    TirMessageMapper INSTANCE = Mappers.getMapper(TirMessageMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "messageType", ignore = true)
    @Mapping(target = "payload", source = "xmlPayload")
    @Mapping(target = "archived", ignore = true)
    @Mapping(target = "version",  ignore = true)
    @Mapping(target = "cid",      ignore = true)
    @Mapping(target = "selected", ignore = true)
    @Mapping(target = "attrs",    ignore = true)
    TirMessage toEntity(TirMessageDto messageDto);
}
