package grant.umnik.soap.service.mapper;

import grant.umnik.soap.service.dto.TrafficRegistrationCardDTO;
import grant.umnik.soap.service.dto.VideoUpload;
import grant.umnik.soap.service.models.TrafficRegistrationCard;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TrafficRegistrationCardMapper {

    TrafficRegistrationCard fromVideoUpload(VideoUpload videoUpload);

    VideoUpload toVideoUpload(TrafficRegistrationCard trafficRegistrationCard);

    List<VideoUpload> toVideoUploadList(List<TrafficRegistrationCard> trafficRegistrationCard);

    List<TrafficRegistrationCardDTO> toTrafficRegistrationCardDTOList(List<TrafficRegistrationCard> trafficRegistrationCard);

}
