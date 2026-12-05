package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.RoleModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRoleRepository
        extends JpaRepository<RoleModel, Long> {

    Optional<RoleModel> findByRoleTypeIgnoreCase(String roleType);
}