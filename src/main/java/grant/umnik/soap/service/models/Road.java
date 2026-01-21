package grant.umnik.soap.service.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "roads")
public class Road extends GenericEntity {

    @Column(name = "name")
    private String name;

    @Column(name = "coordinates")
    private String coordinates;

    @ManyToOne
    @JoinColumn(name = "region_id")
    private Region region;

    @OneToMany(mappedBy = "road")
    private List<TrafficRegistrationCard> trafficCards;

    @Override
    public String toString() {
        return "Road{" +
                "id='" + getId() + '\'' +
                ", name='" + name + '\'' +
                ", coordinates='" + coordinates + '\'' +
                ", regionName=" + region.getName() +
                '}';
    }
}
