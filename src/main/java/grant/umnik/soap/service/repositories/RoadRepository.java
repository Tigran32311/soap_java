package grant.umnik.soap.service.repositories;

import grant.umnik.soap.service.models.Road;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoadRepository extends JpaRepository<Road, String> {
}
