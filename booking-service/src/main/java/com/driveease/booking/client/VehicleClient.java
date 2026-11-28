package com.driveease.booking.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class VehicleClient {

    private final RestClient restClient;

    public VehicleClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8082")
                .build();
    }

    public VehicleResponse getVehicleById(
            Long vehicleId,
            String authorizationHeader) {

        try {

            return restClient
                    .get()
                    .uri("/vehicles/{id}", vehicleId)
                    .header(
                            "Authorization",
                            authorizationHeader
                    )
                    .retrieve()
                    .body(VehicleResponse.class);

        } catch (RestClientException e) {

            return null;
        }
    }

    // ==========================================
    // VEHICLE RESPONSE
    // ==========================================

    public static class VehicleResponse {

        private Long id;
        private String vehicleNumber;
        private String brand;
        private String model;
        private String type;
        private double pricePerDay;
        private boolean available;
        private Long userId;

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
    }
}