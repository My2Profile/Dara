package kz.ruzgaliyev.Daras.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping ("/api/external")
public class OutboundController {
    
    @GetMapping("/data") 
    public String getExternalData(@RequestParam (value = "delay", defaultValue = "0") int delayInSeconds) {
        return "External data";
    }

}
