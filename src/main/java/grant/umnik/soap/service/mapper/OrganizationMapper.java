package grant.umnik.soap.service.mapper;

import grant.umnik.soap.service.dto.OrganizationDTO;
import grant.umnik.soap.service.models.Organization;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrganizationMapper {

    Organization fromOrganizationDTO(OrganizationDTO organizationDTO);

    OrganizationDTO fromOrganization(Organization organization);

    List<OrganizationDTO> fromOrganizations(List<Organization> organizations);
}
