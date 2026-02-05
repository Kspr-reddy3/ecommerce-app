package com.ecommerce.services;

import com.ecommerce.entities.Role;

import java.util.List;

public interface RoleService {
    Role saveRole(Role role);

    Role getRoleById(Long id);

    Role getRoleByName(String name);

    List<Role> getAllRoles();
}
