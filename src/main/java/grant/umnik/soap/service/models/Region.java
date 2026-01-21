package grant.umnik.soap.service.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "regions")
public class Region extends GenericEntity {

    @Column(name = "name")
    @NotNull
    private String name;

    @OneToMany(mappedBy = "region")
    private List<Road> roads;

    @OneToMany(mappedBy = "region")
    private List<Organization> organizations;

    @OneToMany(mappedBy = "region")
    private List<TrafficRegistrationCard> trafficCards;

    @Override
    public String toString() {
        return "Region{" +
                "id='" + getId() + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
