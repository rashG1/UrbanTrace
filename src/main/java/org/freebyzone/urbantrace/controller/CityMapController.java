package org.freebyzone.urbantrace.controller;

import org.freebyzone.urbantrace.map.CityMap;
import org.freebyzone.urbantrace.map.CityMapLoader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read only view of city-map.json so a client knows which flowers and petals exist. */
@RestController
@RequestMapping("/city")
public class CityMapController {

    private final CityMapLoader cityMapLoader;

    public CityMapController(CityMapLoader cityMapLoader) {
        this.cityMapLoader = cityMapLoader;
    }

    @GetMapping("/map")
    public CityMap map() {
        return cityMapLoader.load();
    }
}
