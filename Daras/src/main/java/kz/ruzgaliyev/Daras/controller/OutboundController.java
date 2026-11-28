package kz.ruzgaliyev.Daras.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kz.ruzgaliyev.Daras.service.OutboundService;

@RestController 
@RequestMapping ("/api/external")
public class OutboundController {
    private final OutboundService outboundService;

    public OutboundController(OutboundService outboundService) {
        this.outboundService = outboundService;
    }

    @GetMapping("/data") 
    public String getExternalData(@RequestParam (value = "delay", defaultValue = "0") int delayInSeconds) {
        return outboundService.getExternalData(delayInSeconds);
    }

}
