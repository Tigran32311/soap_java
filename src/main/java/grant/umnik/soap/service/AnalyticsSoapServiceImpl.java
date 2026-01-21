package grant.umnik.soap.service;

import grant.umnik.soap.service.models.TrafficRegistrationCard;
import grant.umnik.soap.service.repositories.TrafficRegistrationCardRepository;
import jakarta.jws.WebService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@WebService(
        serviceName = "AnalyticsService",
        portName = "AnalyticsPort",
        targetNamespace = "http://soap.carsDefinition.umnik.grant/",
        endpointInterface = "grant.umnik.soap.service.AnalyticsSoapService"
)
public class AnalyticsSoapServiceImpl implements AnalyticsSoapService {

    private final TrafficRegistrationCardRepository trafficRegistrationCardRepository;
    private final DocxWordService docxWordService;

    @Autowired
    public AnalyticsSoapServiceImpl(TrafficRegistrationCardRepository trafficRegistrationCardRepository,
                                    DocxWordService docxWordService) {
        this.trafficRegistrationCardRepository = trafficRegistrationCardRepository;
        this.docxWordService = docxWordService;
    }

    @Override
    public List<Double> getIntensity(String trafficRegCardId) {
        // Логика перенесена из вашего REST сервиса сюда
        double busCoefficient = 2.4;
        double truckOver14TonsCoefficient = 1.6;
        double truckUpTo2TonsCoefficient = 1.2;
        double truckUpTo6TonsCoefficient = 1.5;
        double truckUpTo8TonsCoefficient = 1.6;
        double truckUpTo14TonsCoefficient = 1.6;
        double passengerCarCoefficient = 1.0;

        TrafficRegistrationCard card = trafficRegistrationCardRepository.findById(trafficRegCardId).orElse(null);
        if (card == null) {
            // В SOAP ошибки лучше кидать через специфические Exception, но пока сойдет Runtime
            throw new RuntimeException("Card not found for ID: " + trafficRegCardId);
        }

        int numberOfLanes = card.getNumberOfLanes();
        double a = switch (numberOfLanes) {
            case 1 -> 0.1;
            case 2 -> 0.2;
            case 3 -> 0.3;
            case 4 -> 0.4;
            case 5 -> 0.5;
            case 6 -> 0.6;
            default -> 0.1;
        };

        double Nsut = card.getAllQuantity() / 0.076;

        double Npr = a * (card.getBusQuantity() * busCoefficient +
                card.getRoadTrain20TonsQuantity() * truckOver14TonsCoefficient +
                card.getSmallRoadTrainQuantity() * truckOver14TonsCoefficient +
                card.getRoadTrainOver30TonsQuantity() * truckOver14TonsCoefficient +
                card.getTruckOver14TonsQuantity() * truckOver14TonsCoefficient +
                card.getTruckUpTo2Tons() * truckUpTo2TonsCoefficient +
                card.getTruckUpTo6Tons() * truckUpTo6TonsCoefficient +
                card.getTruckUpTo8Tons() * truckUpTo8TonsCoefficient +
                card.getTruckUpTo14Tons() * truckUpTo14TonsCoefficient +
                card.getPassengerCarQuantity() * passengerCarCoefficient +
                card.getMotorcyclesAndMopedsQuantity());

        List<Double> result = new ArrayList<>();
        result.add(Math.round(Nsut * 100.0) / 100.0);
        result.add(Math.round(Npr * 100.0) / 100.0);

        return result;
    }

    @Override
    public byte[] generateReport(String fileName, String trafficRegCardId, String userEmail) throws Exception {
        return docxWordService.generateDocxFile(fileName, userEmail, trafficRegCardId);
    }
}