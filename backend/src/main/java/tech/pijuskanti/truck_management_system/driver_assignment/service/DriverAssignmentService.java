package tech.pijuskanti.truck_management_system.driver_assignment.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import tech.pijuskanti.truck_management_system.admin.respository.AdminRepository;
import tech.pijuskanti.truck_management_system.driver.repository.DriverRepository;
import tech.pijuskanti.truck_management_system.driver_assignment.repository.DriverAssignmentRepository;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.entity.Driver;
import tech.pijuskanti.truck_management_system.entity.DriverAssignment;
import tech.pijuskanti.truck_management_system.enums.DriverAssignmentEnum;
import tech.pijuskanti.truck_management_system.enums.DriverEnum;

@Service
public class DriverAssignmentService {

    AdminRepository adminRepository;
    DriverRepository driverRepository;
	DriverAssignmentRepository driverAssignmentRepository;
	
	
	public DriverAssignmentService(
			AdminRepository adminRepository,
			DriverRepository driverRepository,
			DriverAssignmentRepository driverAssignmentRepository){
		
		this.adminRepository = adminRepository;
		this.driverRepository = driverRepository;
		this.driverAssignmentRepository = driverAssignmentRepository;		
	}
	
	public void assignDriver(Admin admin, Driver driver){
		
		DriverAssignment driverAssignment = new DriverAssignment();
		
		driverAssignment.setAdmin(admin);
		driverAssignment.setDriver(driver);
		driverAssignment.setStatus(DriverAssignmentEnum.AVAILABLE);
		driverAssignment.setJoiningDate(LocalDateTime.now());
		driverAssignmentRepository.save(driverAssignment);
	}
}
