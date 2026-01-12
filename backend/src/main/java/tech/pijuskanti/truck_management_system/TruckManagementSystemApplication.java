package tech.pijuskanti.truck_management_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class TruckManagementSystemApplication {

	public static void main(String[] args) {
		ApplicationContext context = SpringApplication
				.run(TruckManagementSystemApplication.class, args);
		
	}
}
