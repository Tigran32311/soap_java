package grant.umnik.soap.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import grant.umnik.soap.service.models.Status;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmployeeDTO {
    private String id;

    private String firstname;

    private String patronymic;

    private String surname;

    private String email;

    private String password;

    private OrganizationDTO organization;

    private Status status;
}
