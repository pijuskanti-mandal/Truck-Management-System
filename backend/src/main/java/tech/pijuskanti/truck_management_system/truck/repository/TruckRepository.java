package tech.pijuskanti.truck_management_system.truck.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tech.pijuskanti.truck_management_system.entity.Truck;
import tech.pijuskanti.truck_management_system.enums.TruckEnum;

@Repository
public interface TruckRepository extends JpaRepository<Truck, Long>{

	List<Truck> findByAdminId(Long adminId);
	List<Truck> findByAdminIdAndStatus(Long adminId, TruckEnum status);
	Optional<Truck> findByAdminIdAndId(long adminId, long truckId);
}
