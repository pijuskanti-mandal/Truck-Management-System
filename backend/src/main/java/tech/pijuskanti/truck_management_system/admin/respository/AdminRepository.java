package tech.pijuskanti.truck_management_system.admin.respository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tech.pijuskanti.truck_management_system.entity.Admin;


@Repository
public interface AdminRepository extends JpaRepository<Admin, Long>{

	Optional<Admin> findByEmailId(String emailId);
}
