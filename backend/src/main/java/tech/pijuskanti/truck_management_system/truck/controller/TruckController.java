package tech.pijuskanti.truck_management_system.truck.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.persistence.EntityNotFoundException;
import tech.pijuskanti.truck_management_system.entity.Truck;
import tech.pijuskanti.truck_management_system.enums.TruckEnum;
import tech.pijuskanti.truck_management_system.exception.AdminNotFoundException;
import tech.pijuskanti.truck_management_system.exception.TruckNotFoundException;
import tech.pijuskanti.truck_management_system.truck.service.TruckService;

@RestController
@RequestMapping("/admins")
public class TruckController {

	TruckService truckService;
	
	public TruckController(TruckService truckService){
		this.truckService = truckService;
	}
	
	@PostMapping("/upload/{adminId}")
	public ResponseEntity<String> createTruck(
			@PathVariable long adminId,
			@RequestBody Truck truck) {
		
		try {
			truckService.createTruck(adminId, truck);
			
			return ResponseEntity.status(HttpStatus.CREATED)
					.body("Truck succesfully uploaded");
			
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(e.getMessage());
			
		} catch(AdminNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
			
		} catch(DataAccessException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(e.getMessage());
			
		}
	}
	
	
	
	@PatchMapping("/update/{truckId}")
	public ResponseEntity<String> updateTruckDetails(
			@PathVariable long truckId, 
			@RequestBody Truck truck) {
		
		try{
			Truck upatedTruck = truckService
					.updateTruckDetails(truckId, truck);
			
			return ResponseEntity.status(HttpStatus.OK)
					.body("Updated successfully");
			
		} catch(TruckNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
			
		}
	}
	
	
	@PatchMapping("/truck/{truckId}/status")
	public ResponseEntity<String> updateTruckStatus(
			@PathVariable long truckId,
			@RequestParam TruckEnum status) {
		
		try{
			Truck truck = truckService
					.updateTruckStatus(truckId, status);
			
			return ResponseEntity.status(HttpStatus.OK)
					.body("Status updated successfully");
			
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(e.getMessage());
			
		} catch(TruckNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
			
		} catch(IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(e.getMessage());
			
		}
	}
	
	
	
	@GetMapping("/status")
	ResponseEntity<?> getTruckByStatus(@RequestParam long adminId, 
		    @RequestParam  TruckEnum status) {
		
		try {
			List<Truck> trucks =  truckService
					.getTruckByStatus(adminId, status);
			
			if(trucks.isEmpty()) {
				return ResponseEntity.noContent().build();
			}
			return ResponseEntity.ok(trucks);
			
		} catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(e.getMessage());
			
		} catch(AdminNotFoundException e) {
		
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
		}
	}
	
	
	
	@GetMapping("/{adminId}/trucks")
	ResponseEntity<?> getAllTrucks(@PathVariable long adminId){
	
		try {
			List<Truck> trucks = truckService.getAllTrucks(adminId);
			
			if(trucks.isEmpty()) {
				return ResponseEntity.noContent().build();
			}
			return ResponseEntity.ok(trucks);
			
		} catch(AdminNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
			
		}
	}
	
	
	
	@GetMapping("/truck/{truckId}")
	ResponseEntity<?> getTruckById(@PathVariable long truckId) {
		
		try {
			Truck truck = truckService.getTruckById(truckId);
			return ResponseEntity.ok(truck);
			
		} catch(TruckNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(e.getMessage());
			
		}
	}
}
