package com.example.Rideshare.service;

import com.example.Rideshare.dto.CreateRideRequest;
import com.example.Rideshare.dto.RideResponse;
import com.example.Rideshare.exception.BadRequestException;
import com.example.Rideshare.exception.NotFoundException;
import com.example.Rideshare.model.Ride;
import com.example.Rideshare.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    public RideResponse createRide(CreateRideRequest request, String userId) {
        Ride ride = new Ride();
        ride.setUserId(userId);
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        long now = System.currentTimeMillis();
        ride.setCreatedAt(now);
        ride.setUpdatedAt(now);

        Ride saved = rideRepository.save(ride);
        return toResponse(saved);
    }

    public List<RideResponse> getUserRides(String userId) {
        return rideRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<RideResponse> getPendingRides() {
        return rideRepository.findByStatus("REQUESTED")
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public RideResponse acceptRide(String rideId, String driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not available for acceptance");
        }

        ride.setDriverId(driverId);
        ride.setStatus("ACCEPTED");
        ride.setUpdatedAt(System.currentTimeMillis());

        return toResponse(rideRepository.save(ride));
    }

    public RideResponse completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Only accepted rides can be completed");
        }

        ride.setStatus("COMPLETED");
        ride.setUpdatedAt(System.currentTimeMillis());

        return toResponse(rideRepository.save(ride));
    }

    private RideResponse toResponse(Ride r) {
        return new RideResponse(
                r.getId(),
                r.getUserId(),
                r.getDriverId(),
                r.getPickupLocation(),
                r.getDropLocation(),
                r.getStatus(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
