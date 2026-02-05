package com.ecommerce.services.impl;

import com.ecommerce.entities.Role;
import com.ecommerce.repositories.RoleRepository;
import com.ecommerce.services.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

        @Autowired
        private RoleRepository roleRepository;

        @Override
        public Role saveRole(Role role) {
            return roleRepository.save(role);
        }

        @Override
        public Role getRoleById(Long id) {
            return roleRepository.findById(id).orElse(null);
        }

        @Override
        public Role getRoleByName(String name) {
            return roleRepository.findByName(name);
        }

        @Override
        public List<Role> getAllRoles() {
            return roleRepository.findAll();
        }
    }

