package ir.piana.cloud.financial.micro.authorizationserver.data.repository;

import ir.piana.cloud.financial.micro.authorizationserver.data.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
