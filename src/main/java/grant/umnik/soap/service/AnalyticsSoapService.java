package grant.umnik.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(targetNamespace = "http://soap.carsDefinition.umnik.grant/")
public interface AnalyticsSoapService {

    @WebMethod
    List<Double> getIntensity(@WebParam(name = "trafficRegCardId") String trafficRegCardId);

    @WebMethod
    byte[] generateReport(
            @WebParam(name = "fileName") String fileName,
            @WebParam(name = "trafficRegCardId") String trafficRegCardId,
            @WebParam(name = "userEmail") String userEmail // Передаем email вместо UserDetails
    ) throws Exception;
}