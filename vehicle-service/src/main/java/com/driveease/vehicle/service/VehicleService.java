package com.driveease.vehicle.service;

import java.util.Comparator;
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

    // =====================================================
    // CREATE VEHICLE
    // =====================================================

    public Vehicle addVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    // =====================================================
    // GET ALL VEHICLES
    // =====================================================

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    // =====================================================
    // GET VEHICLE BY ID
    // =====================================================

    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    // =====================================================
    // GET VEHICLES BY USER ID
    // =====================================================

    public List<Vehicle> getVehiclesByUserId(Long userId) {
        return vehicleRepository.findByUserId(userId);
    }

    // =====================================================
    // UPDATE VEHICLE
    // =====================================================

    public Vehicle updateVehicle(Long id, Vehicle updatedVehicle) {

        Optional<Vehicle> existingVehicle =
                vehicleRepository.findById(id);

        if (existingVehicle.isPresent()) {

            Vehicle vehicle = existingVehicle.get();

            vehicle.setVehicleNumber(
                    updatedVehicle.getVehicleNumber());

            vehicle.setBrand(
                    updatedVehicle.getBrand());

            vehicle.setModel(
                    updatedVehicle.getModel());

            vehicle.setType(
                    updatedVehicle.getType());

            vehicle.setPricePerDay(
                    updatedVehicle.getPricePerDay());

            vehicle.setAvailable(
                    updatedVehicle.isAvailable());

            vehicle.setUserId(
                    updatedVehicle.getUserId());

            // New fields for trip booking
            vehicle.setCapacity(
                    updatedVehicle.getCapacity());

            vehicle.setDriverId(
                    updatedVehicle.getDriverId());

            return vehicleRepository.save(vehicle);
        }

        return null;
    }

    // =====================================================
    // DELETE VEHICLE
    // =====================================================

    public boolean deleteVehicle(Long id) {

        if (vehicleRepository.existsById(id)) {

            vehicleRepository.deleteById(id);

            return true;
        }

        return false;
    }

    // =====================================================
    // GET AVAILABLE VEHICLES FOR PASSENGERS
    // =====================================================

    public List<Vehicle> getAvailableVehicles(int passengers) {

        return vehicleRepository.findAll()
                .stream()
                .filter(Vehicle::isAvailable)
                .filter(vehicle ->
                        vehicle.getCapacity() >= passengers)
                .filter(vehicle ->
                        vehicle.getDriverId() != null)
                .toList();
    }

    // =====================================================
    // LOAD BALANCING
    // SELECT SMALLEST SUITABLE VEHICLE
    // =====================================================

    public Vehicle findBestVehicle(int passengers) {

        return getAvailableVehicles(passengers)
                .stream()
                .min(Comparator.comparingInt(
                        Vehicle::getCapacity))
                .orElse(null);
    }

    // =====================================================
    // ASSIGN VEHICLE TO TRIP
    // =====================================================

    public Vehicle assignVehicleToTrip(Long vehicleId) {

        Optional<Vehicle> optionalVehicle =
                vehicleRepository.findById(vehicleId);

        if (optionalVehicle.isEmpty()) {
            return null;
        }

        Vehicle vehicle = optionalVehicle.get();

        if (!vehicle.isAvailable()) {
            throw new IllegalArgumentException(
                    "Vehicle is already assigned to another trip");
        }

        if (vehicle.getDriverId() == null) {
            throw new IllegalArgumentException(
                    "No driver is assigned to this vehicle");
        }

        vehicle.setAvailable(false);

        return vehicleRepository.save(vehicle);
    }

    // =====================================================
    // RELEASE VEHICLE AFTER TRIP
    // =====================================================

    public Vehicle releaseVehicle(Long vehicleId) {

        Optional<Vehicle> optionalVehicle =
                vehicleRepository.findById(vehicleId);

        if (optionalVehicle.isEmpty()) {
            return null;
        }

        Vehicle vehicle = optionalVehicle.get();

        vehicle.setAvailable(true);

        return vehicleRepository.save(vehicle);
    }

    // =====================================================
    // ASSIGN DRIVER TO VEHICLE
    // =====================================================

    public Vehicle assignDriver(
            Long vehicleId,
            Long driverId) {

        Optional<Vehicle> optionalVehicle =
                vehicleRepository.findById(vehicleId);

        if (optionalVehicle.isEmpty()) {
            return null;
        }

        Vehicle vehicle = optionalVehicle.get();

        vehicle.setDriverId(driverId);

        return vehicleRepository.save(vehicle);
    }
}