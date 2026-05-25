package com.sict.client_service;

import java.util.List;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class ClientController {

    private final DiscoveryClient discoveryClient;

    public ClientController(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }
    
    @GetMapping("/myreadapp")
public String home(@RequestParam(name="movie", required=false) String movie, Model model) {
    // default to this one if nothing was passed in
    if (movie == null) {
      movie = "ToKillaMockingbird1962";
    }
    model.addAttribute("movie", movie);
    return "index";
}



    @GetMapping("/play")
    public RedirectView play(@RequestParam String title) {
        // 1. Lookup all registered streaming_service instances
        List<ServiceInstance> instances =
            discoveryClient.getInstances("streaming_service");
        if (instances.isEmpty()) {
            throw new IllegalStateException("No streaming_service instances available");
        }
        // 2. Pick one (e.g. first)
        ServiceInstance instance = instances.get(0);
        // 3. Build URL and redirect browser there
        String url = String.format("%s/movie.html?title=%s",
                                   instance.getUri().toString(),
                                   title);
        return new RedirectView(url);
    }
}
