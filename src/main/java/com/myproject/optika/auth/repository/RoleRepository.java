package com.myproject.optika.auth.repository;

import com.myproject.optika.auth.entity.Role;
import com.myproject.optika.auth.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
