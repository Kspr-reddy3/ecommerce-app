package com.ecommerce.services;

import com.ecommerce.dto.UserDTO;
import com.ecommerce.entities.User;

import java.util.List;

public interface UserService {

    UserDTO saveUser(User user);

    UserDTO getUserById(Long id);

    UserDTO getUserByEmail(String email);

    List<UserDTO> getAllUsers();

    void deleteUser(Long id);
}
