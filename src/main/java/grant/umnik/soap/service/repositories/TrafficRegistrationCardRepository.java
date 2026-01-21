package grant.umnik.soap.service.repositories;

import grant.umnik.soap.service.models.Organization;
import grant.umnik.soap.service.models.TrafficRegistrationCard;
import grant.umnik.soap.service.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrafficRegistrationCardRepository extends JpaRepository<TrafficRegistrationCard, String> {

    Optional<TrafficRegistrationCard> findByFileReportName(String cardNumber);

    List<TrafficRegistrationCard> findAllByExecutor(User user);
    List<TrafficRegistrationCard> findAllByExecutorAndRegistrationDateBetween(User user, LocalDate from, LocalDate to);

    List<TrafficRegistrationCard> findAllByVisibleStatusAndOrganization(boolean visible, Organization organization);
    List<TrafficRegistrationCard> findAllByVisibleStatusAndOrganizationAndRegistrationDateBetween(boolean visible, Organization organization, LocalDate from, LocalDate to);
}
