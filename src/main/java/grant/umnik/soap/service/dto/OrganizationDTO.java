package grant.umnik.soap.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrganizationDTO {
    private String id;

    private String name;

    private RegionDTO region;
}
