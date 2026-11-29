package com.driveease.booking.client;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class VehicleClient {

    private static final Logger logger =
            LoggerFactory.getLogger(VehicleClient.class);

    private final RestClient restClient;

    public VehicleClient() {

        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8082")
                .build();
    }

    // Get vehicle by ID
    public VehicleResponse getVehicleById(
            Long vehicleId,
            String authorizationHeader) {

        try {

            return restClient.get()
                    .uri("/vehicles/{id}", vehicleId)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(VehicleResponse.class);

        } catch (RestClientException e) {

            logger.error("Failed to get vehicle with ID {}", vehicleId, e);
            return null;
        }
    }

    // Get available vehicles
    public List<VehicleResponse> getAvailableVehicles(
            int passengers,
            String authorizationHeader) {

        try {

            List<VehicleResponse> vehicles = restClient.get()
                    .uri("/vehicles/available?passengers={passengers}",
                            passengers)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<VehicleResponse>>() {});

            return vehicles != null
                    ? vehicles
                    : Collections.emptyList();

        } catch (RestClientException e) {

            logger.error("Failed to get available vehicles", e);
            return Collections.emptyList();
        }
    }

    // Find best matching vehicle
    public VehicleResponse findBestVehicle(
            int passengers,
            String authorizationHeader) {

        try {

            return restClient.get()
                    .uri("/vehicles/best-match?passengers={passengers}",
                            passengers)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(VehicleResponse.class);

        } catch (RestClientException e) {

            logger.error("Failed to find best matching vehicle", e);
            return null;
        }
    }

    // Assign driver to vehicle
    public VehicleResponse assignDriver(
            Long vehicleId,
            Long driverId,
            String authorizationHeader) {

        try {

            return restClient.put()
                    .uri("/vehicles/{vehicleId}/assign-driver?driverId={driverId}",
                            vehicleId, driverId)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(VehicleResponse.class);

        } catch (RestClientException e) {

            logger.error("Failed to assign driver to vehicle {}", vehicleId, e);
            return null;
        }
    }

    // Assign vehicle to trip
    public VehicleResponse assignVehicleToTrip(
            Long vehicleId,
            String authorizationHeader) {

        try {

            return restClient.put()
                    .uri("/vehicles/{vehicleId}/assign-trip", vehicleId)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(VehicleResponse.class);

        } catch (RestClientException e) {

            logger.error("Failed to assign vehicle to trip {}", vehicleId, e);
            return null;
        }
    }

    // Release vehicle after trip
    public VehicleResponse releaseVehicle(
            Long vehicleId,
            String authorizationHeader) {

        try {

            return restClient.put()
                    .uri("/vehicles/{vehicleId}/release", vehicleId)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(VehicleResponse.class);

        } catch (RestClientException e) {

            logger.error("Failed to release vehicle {}", vehicleId, e);
            return null;
        }
    }

    // Vehicle response DTO
    public static class VehicleResponse {

        private Long id;
        private String vehicleNumber;
        private String brand;
        private String model;
        private String type;
        private double pricePerDay;
        private boolean available;
        private Long userId;
        private int capacity;
        private Long driverId;

        public VehicleResponse() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getVehicleNumber() {
            return vehicleNumber;
        }

        public void setVehicleNumber(String vehicleNumber) {
            this.vehicleNumber = vehicleNumber;
        }

        public String getBrand() {
            return brand;
        }

        public void setBrand(String brand) {
            this.brand = brand;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public double getPricePerDay() {
            return pricePerDay;
        }

        public void setPricePerDay(double pricePerDay) {
            this.pricePerDay = pricePerDay;
        }

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }

        public Long getDriverId() {
            return driverId;
        }

        public void setDriverId(Long driverId) {
            this.driverId = driverId;
        }
    }
}