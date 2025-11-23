
package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.SlotDTO;
import com.nrifintech.training.backend.model.Slot;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {TimeMapper.class, VehicleMapper.class})
public interface SlotMapper {
    SlotDTO toDTO(Slot slot);
}
