package tech.pijuskanti.truck_management_system.driver.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tech.pijuskanti.truck_management_system.entity.Driver;
import tech.pijuskanti.truck_management_system.enums.DriverEnum;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long>{

	boolean existsByEmailId(String emailId);
	boolean existsByEmailIdAndStatus(String emailId, DriverEnum Status);
	Optional<Driver> findByEmailId(String emailId);
	List<Driver> findByStatusAndIdIn(DriverEnum status, 
			Set<Long> driverIdList);
	List<Driver> findByIdIn(Set<Long> driverIdList);
	
	@Query(
	        value = "SELECT * FROM driver WHERE id IN ("
	        		+ "SELECT driver_id FROM driver_assignment WHERE admin_id = :adminId)"
	        		+ " AND status = :status",
	        nativeQuery = true
	    )
	List<Driver> findDriversByAdminIdAndStatus(
			@Param("adminId") Long adminId,                                   
	    	@Param("status") String status
	);
}
