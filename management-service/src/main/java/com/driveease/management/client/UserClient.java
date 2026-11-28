package com.driveease.management.client;

import java.util.Collections;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {

    private final RestTemplate restTemplate;

    public UserClient() {
        this.restTemplate = new RestTemplate();
    }

    public List<UserResponse> getAllUsers(
            String authorizationHeader) {

        String url =
                "http://localhost:8081/api/users";

        try {

            HttpHeaders headers =
                    new HttpHeaders();

            if (authorizationHeader != null &&
                    authorizationHeader.startsWith("Bearer ")) {

                headers.set(
                        "Authorization",
                        authorizationHeader
                );
            }

            HttpEntity<Void> entity =
                    new HttpEntity<>(headers);

            ResponseEntity<List<UserResponse>> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            entity,
                            new ParameterizedTypeReference<
                                    List<UserResponse>>() {}
                    );

            if (response.getBody() == null) {
                return Collections.emptyList();
            }

            return response.getBody();

        } catch (RestClientException e) {

            System.out.println(
                    "User Service error: "
                    + e.getMessage()
            );

            return Collections.emptyList();
        }
    }


    // ==========================================
    // USER RESPONSE
    // ==========================================

    public static class UserResponse {

        private Long id;
        private String name;
        private String email;
        private String phone;
        private String role;

        public UserResponse() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }
}