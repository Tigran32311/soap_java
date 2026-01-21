package grant.umnik.soap.service.mapper;

import grant.umnik.soap.service.dto.RegionDTO;
import grant.umnik.soap.service.models.Region;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RegionMapper {

    List<RegionDTO> fromRegionsDTO(List<Region> regionDTOS);

}
