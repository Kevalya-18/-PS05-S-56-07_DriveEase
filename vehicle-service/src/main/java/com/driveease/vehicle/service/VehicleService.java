package com.driveease.vehicle.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.driveease.vehicle.entity.Vehicle;
import com.driveease.vehicle.repository.VehicleRepository;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    // Create vehicle
    public Vehicle addVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    // Get all vehicles
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    // Get vehicle by ID
    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    // Get vehicles by user ID
    public List<Vehicle> getVehiclesByUserId(Long userId) {
        return vehicleRepository.findByUserId(userId);
    }

    // Update vehicle
    public Vehicle updateVehicle(Long id, Vehicle updatedVehicle) {

        Optional<Vehicle> existingVehicle =
                vehicleRepository.findById(id);

        if (existingVehicle.isPresent()) {

            Vehicle vehicle = existingVehicle.get();

            vehicle.setVehicleNumber(updatedVehicle.getVehicleNumber());
            vehicle.setBrand(updatedVehicle.getBrand());
            vehicle.setModel(updatedVehicle.getModel());
            vehicle.setType(updatedVehicle.getType());
            vehicle.setPricePerDay(updatedVehicle.getPricePerDay());
            vehicle.setAvailable(updatedVehicle.isAvailable());
            vehicle.setUserId(updatedVehicle.getUserId());

            return vehicleRepository.save(vehicle);
        }

        return null;
    }

    // Delete vehicle
    public boolean deleteVehicle(Long id) {

        if (vehicleRepository.existsById(id)) {
            vehicleRepository.deleteById(id);
            return true;
        }

        return false;
    }
}