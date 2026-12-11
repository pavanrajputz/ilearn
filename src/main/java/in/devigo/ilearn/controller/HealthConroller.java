package in.devigo.ilearn.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthConroller {

    @GetMapping("/health")
    public String healthCheck(){
        return "application is working well";
    }
}
