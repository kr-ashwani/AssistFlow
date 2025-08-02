package com.github.krashwani.assistflow.mapper;

import com.github.krashwani.assistflow.annotation.mapper.IgnoreAuditFields;
import com.github.krashwani.assistflow.config.MapperDefaultConfig;
import com.github.krashwani.assistflow.dto.AddressDTO;
import com.github.krashwani.assistflow.domain.model.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperDefaultConfig.class)
public interface AddressMapper {
    @Mapping(target = "current",constant = "true")
    @Mapping(target = "deleted",constant = "false")
    @Mapping(target = "id", ignore = true)
    @IgnoreAuditFields
    Address toEntity(AddressDTO dto);

    AddressDTO toDto(Address address);
}
