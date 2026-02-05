package com.ecommerce.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address       {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    private String phone;

    private String zipcode;

    private String state;

    private String city;

    private String street;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
