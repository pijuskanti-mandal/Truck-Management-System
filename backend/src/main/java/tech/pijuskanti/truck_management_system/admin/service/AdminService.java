package tech.pijuskanti.truck_management_system.admin.service;

import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tech.pijuskanti.truck_management_system.admin.respository.AdminRepository;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.exception.AuthenticationException;

@Service
public class AdminService {
	
	@Autowired
	AdminRepository adminRepository;
	
	
	
	public Admin registration(Admin admin) {

		//checking required fields
		if(admin == null ||
				admin.getName() == null || admin.getName().isBlank()
				|| admin.getEmailId() == null || admin.getEmailId().isBlank()
				|| admin.getPassword() == null || admin.getPassword().isBlank()) {
			return null;
		}
		
		//persists in database then return 
		return adminRepository.save(admin);
	}
	
	
	
	
	public Admin login(String emailId, String password) {

	    Optional<Admin> adminOpt =
	            adminRepository.findByEmailId(emailId);

	    // email not found
	    if (adminOpt.isEmpty()) {
	        throw new AuthenticationException("Invalid credentials");
	    }

	    Admin admin = adminOpt.get();

	    // password mismatch
	    if (!admin.getPassword().equals(password)) {
	        throw new AuthenticationException("Invalid credentials");
	    }

	    return admin;
	}

}
