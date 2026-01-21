package grant.umnik.soap.service.dto;

import grant.umnik.soap.service.models.Role;
import grant.umnik.soap.service.models.Status;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UserInfoDTO {

    private String firstname;

    private String surname;

    private String patronymic;
    @Email
    private String email;

    private Role role;

    private Status status;

}
