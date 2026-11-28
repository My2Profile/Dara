package kz.ruzgaliyev.Daras.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service 
public class OutboundService {

    private static final Logger log = LoggerFactory.getLogger(OutboundService.class);
    private final RestClient restClient;

    public OutboundService(RestClient restClient) {
        this.restClient = restClient;
    }
    
    public String getExternalData(int delayInSeconds) {
        // int delayInSeconds = 5; // Default value

        try {
            String raw = restClient.get()
                .uri("/delay/{n}", delayInSeconds) //("/get")
                .retrieve()
                .body(String.class);
            return raw;
        } catch (RestClientException e) {
            log.warn("Error while calling external service: {}", e.getMessage());
            return "Fallback response: Unable to retrieve data from external service.";
        }
    }

}
