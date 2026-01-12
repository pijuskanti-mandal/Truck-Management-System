package tech.pijuskanti.truck_management_system.admin.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tech.pijuskanti.truck_management_system.admin.service.AdminService;
import tech.pijuskanti.truck_management_system.entity.Admin;
import tech.pijuskanti.truck_management_system.exception.AuthenticationException;

@RestController
@RequestMapping("/admin")
public class AdminController {

	AdminService adminService;
	
	public AdminController(	AdminService adminService) {
		this.adminService = adminService;
	}
	
	
	
	@PostMapping("/registration")
	public ResponseEntity<?> registration(@RequestBody Admin admin) {
		
		try {
			Admin savedAdmin = adminService.registration(admin);

			//missing some fields in admin
			if(savedAdmin == null) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body("Name, email and password are required");
			}
			
			//sucussfully inserted
			else {
				return ResponseEntity.status(HttpStatus.CREATED)
						.body(savedAdmin);
			}
		} catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Internal server error: " + e.getMessage());
		}
	}
	
	

	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody Admin admin) {

	    try {
	        Admin loggedInAdmin = adminService
	                .login(admin.getEmailId(), admin.getPassword());

	        return ResponseEntity.ok(
	                "Login successful. Admin ID: " + loggedInAdmin.getId());

	    } catch (AuthenticationException e) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(e.getMessage());
	    }
	}	
}
