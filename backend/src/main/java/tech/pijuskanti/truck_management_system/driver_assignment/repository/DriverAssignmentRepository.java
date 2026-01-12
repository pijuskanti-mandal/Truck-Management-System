package tech.pijuskanti.truck_management_system.driver_assignment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tech.pijuskanti.truck_management_system.entity.DriverAssignment;
import tech.pijuskanti.truck_management_system.enums.DriverAssignmentEnum;
import tech.pijuskanti.truck_management_system.enums.DriverEnum;

@Repository
public interface DriverAssignmentRepository extends JpaRepository<DriverAssignment, Long>{

	List<DriverAssignment> findByAdminIdAndResignDateIsNull(Long adminId);
	List<DriverAssignment> findByAdminIdAndStatus(long adminId, DriverAssignmentEnum status);
	DriverAssignment findByAdminIdAndDriverIdAndResignDateIsNull(Long adminId, Long driverId);	
	DriverAssignment findByAdminIdAndDriverId(long adminId, long driverId);
}
