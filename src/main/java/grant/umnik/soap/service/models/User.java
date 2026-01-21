package grant.umnik.soap.service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public class User extends GenericEntity {

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private RefreshToken refreshToken;

    @Column(name = "firstname", nullable = false)
    private String firstname;

    @Column(name = "patronymic")
    private String patronymic;

    @Column(name = "surname", nullable = false)
    private String surname;

    @NotEmpty(message = "Email should not be empty")
    @Email
    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "activation_code")
    private String activationCode;

    @NotEmpty(message = "Password should not be empty")
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @OneToMany(mappedBy = "executor", cascade = CascadeType.ALL)
    private List<TrafficRegistrationCard> executingCards;

    @Override
    public String toString() {
        return "User{" +
                "email='" + email + '\'' +
                '}';
    }

//    @OneToMany(mappedBy = "inspector", cascade = CascadeType.ALL)
//    private List<TrafficRegistrationCard> inspectingCards;

}
