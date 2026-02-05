package com.ecommerce.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity                     // Marks this class as a database table
@Table(name = "users")      // Table name in MySQL
@Data                       // Lombok: creates getters/setters
@NoArgsConstructor          // Lombok: creates empty constructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;        // Primary Key

    private String name;

    @Column(unique = true)  // Email must be unique
    private String email;

    private String password;

    private String role;    // user / admin

}
