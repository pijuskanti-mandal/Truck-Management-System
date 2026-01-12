package tech.pijuskanti.truck_management_system.trip.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import tech.pijuskanti.truck_management_system.admin.respository.AdminRepository;
import tech.pijuskanti.truck_management_system.driver.repository.DriverRepository;
import tech.pijuskanti.truck_management_system.driver_assignment.repository.DriverAssignmentRepository;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.entity.Driver;
import tech.pijuskanti.truck_management_system.entity.DriverAssignment;
import tech.pijuskanti.truck_management_system.entity.Trip;
import tech.pijuskanti.truck_management_system.entity.Truck;
import tech.pijuskanti.truck_management_system.enums.DriverAssignmentEnum;
import tech.pijuskanti.truck_management_system.enums.DriverEnum;
import tech.pijuskanti.truck_management_system.enums.TripEnum;
import tech.pijuskanti.truck_management_system.enums.TruckEnum;
import tech.pijuskanti.truck_management_system.exception.AdminNotFoundException;
import tech.pijuskanti.truck_management_system.exception.DriverNotFoundException;
import tech.pijuskanti.truck_management_system.exception.TripNotFoundException;
import tech.pijuskanti.truck_management_system.exception.TruckNotFoundException;
import tech.pijuskanti.truck_management_system.trip.repository.TripRepository;
import tech.pijuskanti.truck_management_system.truck.repository.TruckRepository;

@Service
public class TripService {

	AdminRepository adminRepository;
	TruckRepository truckRepository;
	DriverRepository driverRepository;
	TripRepository tripRepository;
	DriverAssignmentRepository driverAssignmentRepository;
	
	public TripService(AdminRepository adminRepository,
			TruckRepository truckRepository,
			DriverRepository driverRepository,
			TripRepository tripRepository, 
			DriverAssignmentRepository driverAssignmentRepository) {
		
		this.adminRepository = adminRepository;
		this.truckRepository = truckRepository;
		this.driverRepository = driverRepository;
		this.tripRepository = tripRepository;
		this.driverAssignmentRepository = driverAssignmentRepository;
	}
	
	
	
	
	public Trip createTrip(long adminId, long truckId, long driverId, Trip trip) {

        // 1. Validate admin
        Optional<Admin> adminOpt = adminRepository.findById(adminId);
        if (adminOpt.isEmpty()) {
            throw new AdminNotFoundException("Admin not found");
        }
        Admin admin = adminOpt.get();

        // 2. Validate truck
        Optional<Truck> truckOpt = truckRepository.findByAdminIdAndId(adminId, truckId);
        if (truckOpt.isEmpty()) {
            throw new TruckNotFoundException("Truck not found"); 
        }
        Truck truck = truckOpt.get();

        if(truck.getStatus() != TruckEnum.AVAILABLE) {
        	throw new IllegalStateException("Truck is not available");
        }
        
        // 3. Validate driver assignment
        DriverAssignment assignment = driverAssignmentRepository
                .findByAdminIdAndDriverIdAndResignDateIsNull
                (adminId, driverId);
        if (assignment == null) {
            throw new IllegalStateException("Driver is not assigned to this admin");
        }

        if(assignment.getStatus() != DriverAssignmentEnum.AVAILABLE) {
        	throw new IllegalStateException("Driver is not available");
        }
        
        // 4. Set relationships
        trip.setAdmin(admin);
        trip.setTruck(truck);
        trip.setDriverAssignment(assignment);
        
        truck.setStatus(TruckEnum.BOOKING);
        assignment.setStatus(DriverAssignmentEnum.ASSIGNED);
        
        truckRepository.save(truck);
        driverAssignmentRepository.save(assignment);

        // 5. Save trip
        return tripRepository.save(trip);
    }
	
	
	
	public List<Trip> getTripsByStatus(long adminId, TripEnum status) {

	    // 1. Check admin exists
	    Optional<Admin> adminOpt = adminRepository.findById(adminId);
	    if (adminOpt.isEmpty()) {
	        throw new AdminNotFoundException("Admin not found");
	    }

	    // 2. Fetch trips
	    List<Trip> tripList = tripRepository
	    		.findByAdminIdAndStatus(adminId, status);

	    if (tripList.isEmpty()) {
	        throw new TripNotFoundException(
	        		"No trips found with status " + status); 
	    }

	    return tripList;
	}

	
	
	public List<Trip> getAllTrips(long adminId) {

	    // 1. Check admin exists
	    Optional<Admin> adminOpt = adminRepository.findById(adminId);
	    if (adminOpt.isEmpty()) {
	        throw new AdminNotFoundException("Admin not found");
	    }

	    // 2. Fetch trips
	    List<Trip> allTripList = tripRepository.findByAdminId(adminId);

	    if (allTripList.isEmpty()) {
	        throw new TripNotFoundException(
	        		"No trips found for this admin"); 
	    }

	    return allTripList;
	}

	
	
	public Trip getTripById(long tripId) {
		
		Optional<Trip> tripOpt = tripRepository.findById(tripId);

	    if (tripOpt.isEmpty()) {
	        throw new TripNotFoundException("Trip not found");
	    }

	    return tripOpt.get();
	}
	
	
	
	public Trip updateTripDetails(long tripId, Trip trip) {
		
		Optional<Trip> tripOpt = tripRepository
				.findById(tripId);
		
		if(tripOpt.isEmpty()) {
			throw new TripNotFoundException("Invalid trip id");
		}
		
		Trip originalTrip = tripOpt.get();
		
		//trip is in another state except created
		if(originalTrip.getStatus() != TripEnum.CREATED) {
			throw new IllegalStateException(
					"Trip is already started can't be update");
		}
		
		
		if(trip.getMaterialTypes() != null) {
			originalTrip.setMaterialTypes(trip.getMaterialTypes());
		}
		
		if(trip.getCost() != null) {
			originalTrip.setCost(trip.getCost());
		}
		
		if(trip.getPickupLocation() != null) {
			originalTrip.setPickupLocation(trip.getPickupLocation());
		}
		
		if(trip.getDropLocation() != null) {
			originalTrip.setDropLocation(trip.getDropLocation());
		}
		
		if(trip.getDriverAssignment() != null) {
			
			DriverAssignment newAssignment = trip.getDriverAssignment();
			
			if(newAssignment.getStatus() != DriverAssignmentEnum.AVAILABLE) {
				throw new IllegalStateException("Driver is not available");
			}
			//update new driver assignment
			newAssignment.setStatus(DriverAssignmentEnum.ASSIGNED);
			driverAssignmentRepository.save(newAssignment);
			
			//update old driver
			DriverAssignment oldAssignment = originalTrip
					.getDriverAssignment();
			oldAssignment.setStatus(DriverAssignmentEnum.AVAILABLE);
			driverAssignmentRepository.save(oldAssignment);
			
			originalTrip.setDriverAssignment(trip.getDriverAssignment());
		}
		
		if(trip.getTruck() != null) {
			
			Truck newTruck = trip.getTruck();
			
			if(newTruck.getStatus() != TruckEnum.AVAILABLE) {
				throw new IllegalStateException("Truck is not available");
			}
			//update new truck
			newTruck.setStatus(TruckEnum.BOOKING);
			truckRepository.save(newTruck);
			
			//update old truck
			Truck oldTruck = originalTrip.getTruck();
			oldTruck.setStatus(TruckEnum.AVAILABLE);
			truckRepository.save(oldTruck);
			
			originalTrip.setTruck(trip.getTruck());
		}
		
		//set update and time
		originalTrip.setUpdatedAt(LocalDateTime.now());
		
	
		return tripRepository.save(originalTrip);
	}
	
	
	
	public Trip cancelTrip(long tripId) {
		
		//trips details fetching
		Optional<Trip> tripOpt = tripRepository.findById(tripId);
		
		//trip doesn't exists
		if(tripOpt.isEmpty()) {
			throw new TripNotFoundException(
					"Invalid trip id");
		}
		
		Trip trip = tripOpt.get();
		
		//invalid once
		if(trip.getStatus() == TripEnum.CANCELLED) {
			throw new IllegalArgumentException(
					"Trip already cancelled");
		}
		
		//invalid case
		if(trip.getStatus() != TripEnum.CREATED) {
			throw new IllegalStateException(
					"Trip running or completed so can't canceled");
		}
		
		//valid cancel rules:
		//CREATED -> CANCEL
		
		trip.setStatus(TripEnum.CANCELLED);
		
		Truck truck = trip.getTruck();
		DriverAssignment assignment = trip.getDriverAssignment();
		
		truck.setStatus(TruckEnum.AVAILABLE);
		assignment.setStatus(DriverAssignmentEnum.AVAILABLE);
		
		//update their status 
		truckRepository.save(truck);
		driverAssignmentRepository.save(assignment);
		
		
		return tripRepository.save(trip);	
	}

}
