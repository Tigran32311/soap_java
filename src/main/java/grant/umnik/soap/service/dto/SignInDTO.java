package grant.umnik.soap.service.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class SignInDTO {

    @Email
    private String email;

    private String password;
}
