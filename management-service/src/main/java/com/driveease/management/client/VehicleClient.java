package com.driveease.management.client;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

    public List<VehicleResponse> getAllVehicles(
            String authorizationHeader) {

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            return Collections.emptyList();
        }

        try {

            VehicleResponse[] vehicles =
                    restClient
                            .get()
                            .uri("/vehicles")
                            .header(
                                    "Authorization",
                                    authorizationHeader
                            )
                            .retrieve()
                            .body(VehicleResponse[].class);

            if (vehicles == null) {
                return Collections.emptyList();
            }

            return Arrays.asList(vehicles);

        } catch (RestClientException e) {

            System.out.println(
                    "Vehicle Service error: "
                    + e.getMessage()
            );

            return Collections.emptyList();
        }
    }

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