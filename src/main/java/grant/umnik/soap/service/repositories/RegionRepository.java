package grant.umnik.soap.service.repositories;

import grant.umnik.soap.service.models.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegionRepository extends JpaRepository<Region, String> {


}
