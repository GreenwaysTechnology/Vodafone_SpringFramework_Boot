package com.telvora.bff.api;

import com.telvora.bff.api.dto.HomeScreen;
import com.telvora.bff.service.HomeScreenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bff/v1/home")
public class HomeController {

    private final HomeScreenService homeScreenService;

    public HomeController(HomeScreenService homeScreenService) {
        this.homeScreenService = homeScreenService;
    }

    @GetMapping("/{msisdn}")
    public HomeScreen home(@PathVariable String msisdn) {
        return homeScreenService.home(msisdn);
    }
}
