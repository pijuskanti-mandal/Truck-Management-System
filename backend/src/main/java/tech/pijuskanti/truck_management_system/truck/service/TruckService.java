package tech.pijuskanti.truck_management_system.truck.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import tech.pijuskanti.truck_management_system.admin.respository.AdminRepository;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.entity.Truck;
import tech.pijuskanti.truck_management_system.enums.TruckEnum;
import tech.pijuskanti.truck_management_system.exception.AdminNotFoundException;
import tech.pijuskanti.truck_management_system.exception.TruckNotFoundException;
import tech.pijuskanti.truck_management_system.truck.repository.TruckRepository;

@Service
public class TruckService {
	
	AdminRepository adminRepository; 
	TruckRepository truckRepository;
	
	public TruckService(   
			AdminRepository adminRepository,
			TruckRepository truckRepository) {
		
		this.adminRepository = adminRepository;
		this.truckRepository = truckRepository;
	}
	
	
	
	public Truck createTruck(long adminId, Truck truck) {
	
		if(truck.getType() == null) {
			throw new IllegalArgumentException("Truck details missing");
		}
		//check admin existence
		Optional<Admin> adminOpt = adminRepository
				.findById(adminId);

		if(adminOpt.isEmpty()) {
			throw new AdminNotFoundException("Admin doesn't exists");
		}
		
		//include admin into truck
		truck.setStatus(TruckEnum.AVAILABLE);
		truck.setAdmin(adminOpt.get());
		
		//insert truck details into database
		Truck savedTruck = truckRepository.save(truck);
		
		return savedTruck;
	}
	
	
	
	public Truck updateTruckDetails(long truckId, Truck truck) {
	
		Optional<Truck> originalTruckOpt = truckRepository
				.findById(truckId);

		if(originalTruckOpt.isEmpty()) {
			throw new TruckNotFoundException("Truck doesn't exists");
		}
		
		Truck originalTruck = originalTruckOpt.get();
	
		if(truck.getType() != null) {
			originalTruck.setType(truck.getType());
		}
		
		if(truck.getStatus() != null) {
			originalTruck.setStatus(truck.getStatus());
		}
		
		if(truck.getInsurance() != null) {
			originalTruck.setInsurance(truck.getInsurance());
		}
		
	    return truckRepository.save(originalTruck);
	}
	
	
	// AVAILABLE -> MAINTAINANCE  OR MAINTAINANCE -> AVAILABLE
	public Truck updateTruckStatus(long truckId, TruckEnum status) {
		
		if((status == null) ||
				(status != TruckEnum.AVAILABLE
				&& status != TruckEnum.MAINTENANCE)) {
			throw new IllegalArgumentException("Invalid target status");
		}
		
		Optional<Truck> truckOpt = 
    			truckRepository.findById(truckId);
		
    	if(truckOpt.isEmpty()) {
    		throw new TruckNotFoundException("Truck doesn't exists");
    	}
    	
    	Truck truck = truckOpt.get();
    	
    	if(truck.getStatus() == TruckEnum.RUNNING) {
    		throw new IllegalStateException("Truck is currently running"); 
    	}
    	
    	truck.setStatus(status);
    	return truckRepository.save(truck); 
	}
	
	
	
	public List<Truck> getTruckByStatus(
			long adminId, TruckEnum status) {
		 
		if((status == null) ||
				(status != TruckEnum.AVAILABLE
				&& status != TruckEnum.RUNNING
				&& status != TruckEnum.MAINTENANCE)) {
			throw new IllegalArgumentException("invalid status");
		}
		if(!adminRepository.existsById(adminId)) {
			throw new AdminNotFoundException("Admin doesn't exists");
		}
		
		return truckRepository.findByAdminIdAndStatus(
				adminId, status);
	}
	
	
	
	public List<Truck> getAllTrucks(long adminId) {
		
		if(!adminRepository.existsById(adminId)) {
			throw new AdminNotFoundException("Admin doesn't exists");
		}
		return truckRepository.findByAdminId(adminId);
	}
	
	
	
    public Truck getTruckById(long truckId) {

    	Optional<Truck> truckOpt = 
    			truckRepository.findById(truckId);
    	
    	if(truckOpt.isEmpty()) {
    		throw new TruckNotFoundException("Truck not found");
    	}
    	
    	return truckOpt.get();
    }
}
