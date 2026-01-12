package tech.pijuskanti.truck_management_system.trip.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tech.pijuskanti.truck_management_system.entity.Trip;
import tech.pijuskanti.truck_management_system.enums.TripEnum;
import tech.pijuskanti.truck_management_system.exception.AdminNotFoundException;
import tech.pijuskanti.truck_management_system.exception.DriverNotFoundException;
import tech.pijuskanti.truck_management_system.exception.TripNotFoundException;
import tech.pijuskanti.truck_management_system.exception.TruckNotFoundException;
import tech.pijuskanti.truck_management_system.trip.service.TripService;

@RestController
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;
	
	public TripController(TripService tripService) {
		this.tripService = tripService; 
	}
	
	
	
	@PostMapping("/create")
    public ResponseEntity<?> createTrip(
            @RequestParam long adminId,
            @RequestParam long truckId,
            @RequestParam long driverId,
            @RequestBody Trip trip) {

        try {
            Trip savedTrip = tripService.createTrip(adminId, truckId, driverId, trip);
            return ResponseEntity.status(HttpStatus.CREATED)
            		.body(savedTrip);

        } catch (AdminNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
            		.body(e.getMessage());

        } catch (DriverNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
            		.body(e.getMessage());

        } catch (RuntimeException e) { 
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            		.body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong: " + e.getMessage());
        }
    }

	
	
	@GetMapping("/status")
	public ResponseEntity<?> getTripsByStatus(
			@RequestParam Long adminId, 
			@RequestParam TripEnum status) {
		
		try {
	        List<Trip> trips = tripService.getTripsByStatus(adminId, status);
	        return ResponseEntity.ok(trips);

	    } catch (AdminNotFoundException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	        		.body(e.getMessage());

	    } catch (TruckNotFoundException e) { 
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	        		.body(e.getMessage());

	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong: " + e.getMessage());
	    }
	}
	

	
	@GetMapping("/adminId/{adminId}")
	public ResponseEntity<?> getAllTrips(
			@PathVariable Long adminId) {
		
	    try {
	        List<Trip> trips = tripService.getAllTrips(adminId);
	        return ResponseEntity.ok(trips);

	    } catch (AdminNotFoundException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	        		.body(e.getMessage());

	    } catch (TripNotFoundException e) { 
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	        		.body(e.getMessage());
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong: " + e.getMessage());
	    }
	}

	
	
	@GetMapping("/id/{tripId}")
	public ResponseEntity<?> getTripById(@PathVariable Long tripId) {

	    try {
	        Trip trip = tripService.getTripById(tripId);
	        return ResponseEntity.ok(trip);

	    } catch (TripNotFoundException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(e.getMessage());

	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("Something went wrong: " + e.getMessage());
	    }
	}

	
	//update trip
	//cancel trip
	
	@PatchMapping("/update/{tripId}")
	public ResponseEntity<String> updateTripDetails(
			@PathVariable long tripId,
			@RequestBody Trip trip) {
		
		try {
			Trip updatedTrip = tripService
					.updateTripDetails(tripId, trip);
			return ResponseEntity.ok("Trip updated successfully");
			
		} catch(TripNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body("Invalid trip id");
			
		} catch(IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(e.getMessage());
			
		} catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Something went wrong " + e.getMessage());
		}
	}
	
	
	@PatchMapping("/cancel/{tripId}")
	public ResponseEntity<String> cancelTrip(
			@PathVariable long tripId) {
		
		try {
			tripService.cancelTrip(tripId);
			return ResponseEntity.ok("successfully trip cancelled");
			
		} catch (TripNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
			
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(e.getMessage());
			
		} catch(IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(e.getMessage());
			
		} catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Something went wrong: " + e.getMessage());
			
		}
	}
}
