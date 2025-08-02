package com.github.krashwani.assistflow.mapper;

import com.github.krashwani.assistflow.annotation.mapper.IgnoreAuditFields;
import com.github.krashwani.assistflow.config.MapperDefaultConfig;
import com.github.krashwani.assistflow.dto.CustomerDTO;
import com.github.krashwani.assistflow.domain.model.Customer;
import org.mapstruct.Mapper;

@Mapper(config = MapperDefaultConfig.class, uses = AddressMapper.class)
public interface CustomerMapper {

    @IgnoreAuditFields
    Customer toEntity(CustomerDTO source);
    CustomerDTO toDto(Customer source);
}
