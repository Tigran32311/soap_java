package grant.umnik.soap.service.mapper;

import grant.umnik.soap.service.dto.RoadDTO;
import grant.umnik.soap.service.models.Road;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoadMapper {

    Road fromRoadDTO(RoadDTO roadDTO);

    RoadDTO fromRoad(Road road);

    List<RoadDTO> fromRoads(List<Road> roads);
}
