package com.example.spring_boot_docker;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.EurekaClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class CallHiController {
    private static final Logger logger = LoggerFactory.getLogger(CallHiController.class);

    @Value("${spring.application.name}")
    private String appName;

    private final EurekaClient eurekaClient;
    private final RestClient.Builder restClientBuilder;

    @Autowired
    public CallHiController(@Lazy EurekaClient eurekaClient, RestClient.Builder restClientBuilder) {
        this.eurekaClient = eurekaClient;
        this.restClientBuilder = restClientBuilder;
    }

    @GetMapping("/gethi")
    public String index() {
        logger.debug("Received request to /gethi endpoint");
        logger.debug("Application name: {}", appName);

        InstanceInfo service = eurekaClient
                .getApplication("mic-ser")
                .getInstances()
                .get(0);

        String hostName = service.getHostName();
        int port = service.getPort();
        logger.debug("Retrieved service instance - hostname: {}, port: {}", hostName, port);

        String serviceUrl = "http://" + hostName + ":" + port + "/hi";
        logger.debug("Calling service at URL: {}", serviceUrl);

        RestClient restClient = restClientBuilder.build();
        String response = restClient.get()
                .uri(serviceUrl)
                .retrieve()
                .body(String.class);

        logger.debug("Received response: {}", response);
        return ">> " + response;
    }

}