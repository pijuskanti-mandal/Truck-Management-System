package tech.pijuskanti.truck_management_system.trip.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tech.pijuskanti.truck_management_system.entity.Trip;
import tech.pijuskanti.truck_management_system.enums.TripEnum;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

	List<Trip> findByAdminIdAndStatus(Long adminId, TripEnum status);
	List<Trip> findByAdminId(Long adminId);
}
