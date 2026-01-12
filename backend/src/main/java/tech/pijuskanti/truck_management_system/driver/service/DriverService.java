package tech.pijuskanti.truck_management_system.driver.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import tech.pijuskanti.truck_management_system.admin.respository.AdminRepository;
import tech.pijuskanti.truck_management_system.admin.service.AdminService;
import tech.pijuskanti.truck_management_system.driver.repository.DriverRepository;
import tech.pijuskanti.truck_management_system.driver_assignment.repository.DriverAssignmentRepository;
import tech.pijuskanti.truck_management_system.driver_assignment.service.DriverAssignmentService;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.entity.Driver;
import tech.pijuskanti.truck_management_system.entity.DriverAssignment;
import tech.pijuskanti.truck_management_system.enums.DriverAssignmentEnum;
import tech.pijuskanti.truck_management_system.enums.DriverEnum;
import tech.pijuskanti.truck_management_system.exception.AdminNotFoundException;
import tech.pijuskanti.truck_management_system.exception.DriverAssignmentNotFoundException;
import tech.pijuskanti.truck_management_system.exception.DriverNotFoundException;

@Service
public class DriverService {

	AdminRepository adminRepository;
	DriverRepository driverRepository;
	DriverAssignmentService driverAssignmentService;
	DriverAssignmentRepository driverAssignmentRepository;
	
	
	public DriverService(
			DriverRepository driverRepository,
			AdminRepository adminRepository,
			DriverAssignmentService driverAssignmentService,
			DriverAssignmentRepository driverAssignmentRepository){
		
		this.adminRepository = adminRepository;
		this.driverRepository = driverRepository;
		this.driverAssignmentService = driverAssignmentService;
		this.driverAssignmentRepository = driverAssignmentRepository;
	}
	
	
	public Driver assignDriverToAdmin(
			Long adminId, Driver driver) {
    
		// 1. Validate input 
	    if (adminId == null || driver == null 
	    		|| driver.getEmailId() == null) {
	    	throw new IllegalArgumentException("Email is required");
	    }

	    // 2. Check admin existence
	    Optional<Admin> adminOpt = adminRepository.findById(adminId);
	    if (adminOpt.isEmpty()) {
	    	throw new AdminNotFoundException("Admin doesn't exists");
	    }

	    Admin admin = adminOpt.get();
	    String emailId = driver.getEmailId();

	    // 3. Fetch driver ONCE
	    Optional<Driver> existingDriverOpt = driverRepository
	    		.findByEmailId(emailId);

	    Driver savedDriver;

	    
	    if (existingDriverOpt.isEmpty()) {
	        // Case 1: New driver
	    	//set status 'AVAILABLE'
		    driver.setStatus(DriverEnum.ACTIVE);
	        savedDriver = driverRepository.save(driver);
	        
	    } else {
	        Driver existingDriver = existingDriverOpt.get();

	        // Case 2: Driver exists but inactive -> reactivate
	        if (existingDriver.getStatus() == DriverEnum.INACTIVE) {
	            existingDriver.setStatus(DriverEnum.ACTIVE);
	            savedDriver = driverRepository.save(existingDriver);
	            
	        } 
	        // Case 3: Driver already active -> reject
	        else {	            
	            throw new IllegalStateException("Driver already exists");
	            
	        }
	    }

	    // 4. Assignment after persistence
	    driverAssignmentService.assignDriver(admin, savedDriver);

	    return savedDriver;
	}

	
	
	public Driver unassignDriverFromAdmin(long adminId, long driverId) {

		// 1. Validate driver existence
	    Optional<Driver> driverOpt = driverRepository.findById(driverId);
	    if (driverOpt.isEmpty()) {
	    	throw new DriverNotFoundException("Driver not found");	        
	    }


	    // 2. Validate assignment
	    DriverAssignment assignment =
	            driverAssignmentRepository
	            .findByAdminIdAndDriverIdAndResignDateIsNull(adminId, driverId);

	    if (assignment == null) {
	    	throw new DriverAssignmentNotFoundException(
	    			"Driver is not assigned to this admin");
	    }

    
	    // 3. Business rule check
	    if (!assignment.getStatus().equals(DriverAssignmentEnum.AVAILABLE)) {	        
	    	throw new IllegalStateException(
	    			"Driver is currently engaged and cannot be unassigned");  	
	    }
    
	    // 4. Unassign
	    assignment.setStatus(DriverAssignmentEnum.RESIGNED);
	    assignment.setResignDate(LocalDateTime.now());
	    driverAssignmentRepository.save(assignment);

	    
	    Driver driver = driverOpt.get();
	    driver.setStatus(DriverEnum.INACTIVE);
	    
	    return driverRepository.save(driver);
	}

	
	
    public Driver getDriverById(Long driverId) {
    	Optional<Driver> driverOpt =  driverRepository.findById(driverId);
    	
    	if(driverOpt.isEmpty()) {
    		throw new DriverNotFoundException("Driver not found");
    	}
        
    	return driverOpt.get();
	}
	
	
    
    public List<Driver> getAllDrivers(Long adminId) {
    	
        // 1. Fetch all driver assignments for the admin where resignDate is null
        List<DriverAssignment> assignments = driverAssignmentRepository
                .findByAdminIdAndResignDateIsNull(adminId);

        // 2. If no assignments exist, return empty list
        if (assignments.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. Collect unique driver IDs from assignments
        Set<Long> driverIdSet = new HashSet<>();
        for (DriverAssignment da : assignments) {
            driverIdSet.add(da.getDriver().getId());
        }

        // 4. Fetch drivers by IDs
        List<Driver> driverList = driverRepository.findByIdIn(driverIdSet);

        return driverList;
    }
    
    
    
	public List<Driver> getDriversByEmploymentStatus(
			Long adminId, DriverEnum status) {
		
		List<Driver> drivers = driverRepository
				.findDriversByAdminIdAndStatus(adminId, status.name());

		return drivers;
	}
	
	
	public List<Driver> getDriversByAssignmentStatus(long adminId,
			DriverAssignmentEnum assignmentStatus) {
		
		List<DriverAssignment> assignments = driverAssignmentRepository
				.findByAdminIdAndStatus(adminId, assignmentStatus);
		
		//drivers not exists
		if(assignments.isEmpty()) {	
			System.out.println("Fuck");
			return Collections.emptyList(); 
	    }
				
		Set<Long> driverIds = new HashSet<>();
	    for (DriverAssignment da : assignments) {
	        driverIds.add(da.getDriver().getId());
	    }
				
	    return driverRepository.findByIdIn(driverIds);
	}
}
