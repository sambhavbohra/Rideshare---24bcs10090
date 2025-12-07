package com.example.Rideshare.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "rides")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ride {

    @Id
    private String id;

    private String userId;       // Passenger ID
    private String driverId;     // Driver ID (null initially)
    private String pickupLocation;
    private String dropLocation;
    private String status;       // REQUESTED, ACCEPTED, COMPLETED

    private Long createdAt;
    private Long updatedAt;
}
