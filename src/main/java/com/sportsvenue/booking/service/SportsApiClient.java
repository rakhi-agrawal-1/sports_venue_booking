package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.SportDto;
import com.sportsvenue.booking.entity.Sport;
import com.sportsvenue.booking.repository.SportRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class SportsApiClient {

    private static final Logger log = Logger.getLogger(SportsApiClient.class.getName());

    private WebClient.Builder webClientBuilder;
    private SportRepository sportRepository;

    public SportsApiClient(WebClient.Builder webClientBuilder, SportRepository sportRepository) {
        this.webClientBuilder = webClientBuilder;
        this.sportRepository = sportRepository;
    }

    @Value("${sports.api.url}")
    private String sportsApiUrl;

    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = webClientBuilder.baseUrl(sportsApiUrl).build();
    }

    /**
     * Fetch sports from external API and cache them in database
     */
    public List<SportDto> getAllSports() {
        try {
            List<Sport> cachedSports = sportRepository.findAll();
            if (!cachedSports.isEmpty()) {
                return cachedSports.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            }

            List<Map<String, Object>> sportsData = webClient.get()
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();

            if (sportsData != null) {
                List<Sport> sports = sportsData.stream()
                    .map(this::mapToSportEntity)
                    .collect(Collectors.toList());

                sportRepository.saveAll(sports);

                return sports.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            }

        } catch (Exception e) {
            log.log(Level.SEVERE, "Error fetching sports from external API", e);
            List<Sport> cachedSports = sportRepository.findAll();
            return cachedSports.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        }

        return List.of();
    }

    /**
     * Validate if a sport code exists
     */
    public boolean isValidSportCode(String sportCode) {
        List<SportDto> sports = getAllSports();
        return sports.stream()
            .anyMatch(sport -> sport.getSportCode().equals(sportCode));
    }

    private Sport mapToSportEntity(Map<String, Object> sportData) {
        String sportCode = (String) sportData.get("sport_code");
        String sportName = (String) sportData.get("sport_name");
        String description = (String) sportData.get("description");

        Sport sport = new Sport();
        sport.setSportCode(sportCode);
        sport.setSportName(sportName);
        sport.setDescription(description);
        return sport;
    }

    private SportDto convertToDto(Sport sport) {
        return new SportDto(sport.getSportCode(), sport.getSportName(), sport.getDescription());
    }
}