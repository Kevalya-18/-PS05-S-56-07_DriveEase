package com.driveease.management.client;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BookingClient {

    private final RestClient restClient;

    public BookingClient() {

        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8083")
                .build();
    }

    public List<BookingResponse> getAllBookings(
            String authorizationHeader) {

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            return Collections.emptyList();
        }

        try {

            BookingResponse[] bookings =
                    restClient
                            .get()
                            .uri("/bookings")
                            .header(
                                    "Authorization",
                                    authorizationHeader
                            )
                            .retrieve()
                            .body(BookingResponse[].class);

            if (bookings == null) {
                return Collections.emptyList();
            }

            return Arrays.asList(bookings);

        } catch (RestClientException e) {

            System.out.println(
                    "Booking Service error: "
                    + e.getMessage()
            );

            return Collections.emptyList();
        }
    }

    public static class BookingResponse {

        private Long id;
        private Long userId;
        private Long vehicleId;
        private String startDate;
        private String endDate;
        private double totalAmount;
        private String status;

        public BookingResponse() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getVehicleId() {
            return vehicleId;
        }

        public void setVehicleId(Long vehicleId) {
            this.vehicleId = vehicleId;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}