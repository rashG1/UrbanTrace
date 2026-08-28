package org.freebyzone.fourpetalsbloom.map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

@Component
public class CityMapLoader {

    private final ObjectMapper objectMapper;
    private CityMap cachedCityMap;

    public CityMapLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public CityMap load() {
        if (cachedCityMap == null) {
            cachedCityMap = readFromClasspath("city-map.json");
        }
        return cachedCityMap;
    }

    public CityMap load(String classpathLocation) {
        return readFromClasspath(classpathLocation);
    }

    private CityMap readFromClasspath(String classpathLocation) {
        try (InputStream inputStream = new ClassPathResource(classpathLocation).getInputStream()) {
            return objectMapper.readValue(inputStream, CityMap.class);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load city map from " + classpathLocation, e);
        }
    }
}
