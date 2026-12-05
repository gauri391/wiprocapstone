package com.campus.registration.service;

import com.campus.registration.dto.WorkshopDto;
import com.campus.registration.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Microservice communication: the Registration Service calls the Workshop Service over REST.
 * The student's own JWT is forwarded in the Authorization header.
 */
@Component
public class WorkshopClient {

    private final RestClient restClient;

    public WorkshopClient(@Value("${workshop.service.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /** Checks the workshop exists and returns its details (404 if it does not). */
    public WorkshopDto getWorkshop(Long id, String authHeader) {
        try {
            return restClient.get()
                    .uri("/api/workshops/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .retrieve()
                    .body(WorkshopDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id " + id);
        } catch (HttpClientErrorException e) {
            throw new ApiException(HttpStatus.valueOf(e.getStatusCode().value()), "Workshop service rejected the request");
        } catch (ResourceAccessException e) {
            throw unavailable();
        }
    }

    /** Takes one seat. Fails with 400 if the workshop is full. */
    public void reserveSeat(Long id, String authHeader) {
        try {
            restClient.post()
                    .uri("/api/workshops/{id}/reserve", id)
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id " + id);
        } catch (HttpClientErrorException.BadRequest e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No seats available for this workshop");
        } catch (HttpClientErrorException e) {
            throw new ApiException(HttpStatus.valueOf(e.getStatusCode().value()), "Workshop service rejected the request");
        } catch (ResourceAccessException e) {
            throw unavailable();
        }
    }

    /** Gives a seat back. Best effort: never throws. */
    public void releaseSeat(Long id, String authHeader) {
        try {
            restClient.post()
                    .uri("/api/workshops/{id}/release", id)
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
            // nothing more we can do here
        }
    }

    private ApiException unavailable() {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Workshop service is not reachable. Try again shortly");
    }
}
