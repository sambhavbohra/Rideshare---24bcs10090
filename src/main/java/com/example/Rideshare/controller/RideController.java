package com.example.Rideshare.controller;

import com.example.Rideshare.dto.CreateRideRequest;
import com.example.Rideshare.dto.RideResponse;
import com.example.Rideshare.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    @Autowired
    private RideService rideService;

    // TEMP: we pass userId/driverId via headers until JWT filter is ready

    @PostMapping("/rides")
    public ResponseEntity<RideResponse> createRide(
            @Valid @RequestBody CreateRideRequest request,
            @RequestHeader("X-User-Id") String userId) {

        RideResponse ride = rideService.createRide(request, userId);
        return new ResponseEntity<>(ride, HttpStatus.CREATED);
    }

    @GetMapping("/user/rides")
    public ResponseEntity<List<RideResponse>> getUserRides(
            @RequestHeader("X-User-Id") String userId) {

        List<RideResponse> rides = rideService.getUserRides(userId);
        return new ResponseEntity<>(rides, HttpStatus.OK);
    }

    @GetMapping("/driver/rides/requests")
    public ResponseEntity<List<RideResponse>> getPendingRides() {
        List<RideResponse> rides = rideService.getPendingRides();
        return new ResponseEntity<>(rides, HttpStatus.OK);
    }

    @PostMapping("/driver/rides/{rideId}/accept")
    public ResponseEntity<RideResponse> acceptRide(
            @PathVariable String rideId,
            @RequestHeader("X-Driver-Id") String driverId) {

        RideResponse ride = rideService.acceptRide(rideId, driverId);
        return new ResponseEntity<>(ride, HttpStatus.OK);
    }

    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable String rideId) {
        RideResponse ride = rideService.completeRide(rideId);
        return new ResponseEntity<>(ride, HttpStatus.OK);
    }
}
