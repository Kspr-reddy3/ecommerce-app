package com.ecommerce.dto;

import lombok.*;

@Data
@Builder
public class AddressDto {
    private Long id;
    private Long userId;
    private String fullName;
    private String phone;
    private String zipcode;
    private String state;
    private String city;
    private String street;
}
