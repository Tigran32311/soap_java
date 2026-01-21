package grant.umnik.soap.service.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "organizations")
public class Organization extends GenericEntity {

    @Column(name = "name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "region_id")
    private Region region;

    @OneToMany(mappedBy = "organization")
    private List<User> users;

    @OneToMany(mappedBy = "organization")
    private List<TrafficRegistrationCard> trafficCards;

    @Override
    public String toString() {
        return "Organization{" +
                "id='" + getId() + '\'' +
                "name='" + name + '\'' +
                ", region=" + region +
                '}';
    }
}
