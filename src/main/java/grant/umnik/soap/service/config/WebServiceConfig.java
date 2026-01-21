package grant.umnik.soap.service.config;

import grant.umnik.soap.service.AnalyticsSoapService;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebServiceConfig {

    @Autowired
    private Bus bus;

    @Autowired
    private AnalyticsSoapService analyticsSoapService;

    @Bean
    public Endpoint endpoint() {
        EndpointImpl endpoint = new EndpointImpl(bus, analyticsSoapService);
        // Сервис будет доступен по адресу: http://localhost:8082/services/AnalyticsService
        endpoint.publish("/AnalyticsService");
        return endpoint;
    }
}