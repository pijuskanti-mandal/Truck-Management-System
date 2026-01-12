package tech.pijuskanti.truck_management_system.driver.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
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

import tech.pijuskanti.truck_management_system.admin.controller.AdminController;
import tech.pijuskanti.truck_management_system.driver.service.DriverService;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.entity.Driver;
import tech.pijuskanti.truck_management_system.enums.DriverAssignmentEnum;
import tech.pijuskanti.truck_management_system.enums.DriverEnum;
import tech.pijuskanti.truck_management_system.exception.AdminNotFoundException;
import tech.pijuskanti.truck_management_system.exception.DriverAssignmentNotFoundException;
import tech.pijuskanti.truck_management_system.exception.DriverNotFoundException;
import tech.pijuskanti.truck_management_system.trip.repository.TripRepository;

@RestController
@RequestMapping("/drivers")
public class DriverController {
	
	DriverService driverService;
	
	public DriverController(DriverService driverService) {
		this.driverService = driverService;
	}
	
	
	
	@PostMapping("/assign-driver/{adminId}")
	public ResponseEntity<String> assignDriverToAdmin(
			@PathVariable long adminId, 
			@RequestBody Driver driver) {
	
		try {
			driverService.assignDriverToAdmin(adminId, driver);
			
			return ResponseEntity.status(HttpStatus.OK)
					.body("Successfully assigned"); 
			
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Email is required");
			
		} catch(AdminNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body("Admin doesn't exists");
			
		} catch(IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
            		.body("Driver already exists");
			
		} catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong: " + e.getMessage());
            
        }
	}
	
	
	
	@PatchMapping("/{driverId}/admins/{adminId}")
	public ResponseEntity<?> unassignDriverFromAdmin(
	        @PathVariable long adminId,
	        @PathVariable long driverId) {
		
		try {
			Driver driver = driverService
			       .unassignDriverFromAdmin(adminId, driverId);
			
			return ResponseEntity.ok("Driver successfully unassigned");
			
		} catch(DriverNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body("Driver not found");
			
		} catch(DriverAssignmentNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body("Driver is not assigned to this admin");
			
		} catch(IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body("Driver is currently engaged and cannot be unassigned");
		
		} catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong: " + e.getMessage());
        
		}		
	}

	
	
	@GetMapping("/id/{driverId}")
	public ResponseEntity<?> getDriverById(@PathVariable long driverId) {
	    try {
	        Driver driver = driverService.getDriverById(driverId);
	        return ResponseEntity.ok(driver);
	    
	    } catch (DriverNotFoundException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(e.getMessage());
	    
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("Something went wrong: " + e.getMessage());
	    
	    }
	}

	
	
	@GetMapping("/admin/{adminId}/drivers")
	public ResponseEntity<List<Driver>> getAllDrivers(
			@PathVariable long adminId) {

	    List<Driver> drivers = driverService.getAllDrivers(adminId);

	    if (drivers.isEmpty()) {
	        return ResponseEntity.noContent().build(); 
	    }

	    return ResponseEntity.ok(drivers);
	}

	
	
	
	@GetMapping("/status")
	public ResponseEntity<List<Driver>> getDriversByEmploymentStatus(
			@RequestParam long adminId, 
			@RequestParam DriverEnum status){
		
		List<Driver> drivers =  driverService
				.getDriversByEmploymentStatus(adminId, status);
		
		if(drivers.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		
		return ResponseEntity.ok(drivers);
	}
	
	
	
	@GetMapping("/assignment-status")
	public ResponseEntity<List<Driver>> getDriverByAssignmentStatus(
	        @RequestParam long adminId,
	        @RequestParam DriverAssignmentEnum assignmentStatus) {

	    List<Driver> drivers = driverService
	    		.getDriversByAssignmentStatus(adminId, assignmentStatus); 
	    
	    if (drivers.isEmpty()) {
	        return ResponseEntity.noContent().build();
	    }

	    return ResponseEntity.ok(drivers);
	}

}
