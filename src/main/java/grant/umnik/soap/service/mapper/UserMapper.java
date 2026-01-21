package grant.umnik.soap.service.mapper;

import grant.umnik.soap.service.dto.DirectorDTO;
import grant.umnik.soap.service.dto.EmployeeDTO;
import grant.umnik.soap.service.dto.PhysicalPersonDTO;
import grant.umnik.soap.service.dto.UserInfoDTO;
import grant.umnik.soap.service.models.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User fromDirectorDTO(DirectorDTO directorDTO);

    DirectorDTO fromUserToDirDTO(User user);

    List<DirectorDTO> fromUsersToDirectorDTO(List<User> users);

    User fromEmployeeDTO(EmployeeDTO employeeDTO);

    EmployeeDTO fromUserToEmpDTO(User user);

    List<EmployeeDTO> fromUserListToEmpDTOList(List<User> employees);

    User fromPhPersonDTO(PhysicalPersonDTO personDTO);

    PhysicalPersonDTO fromUserToPhPersonDTO(User person);

    UserInfoDTO fromUserToUserInfoDTO(User user);
}
