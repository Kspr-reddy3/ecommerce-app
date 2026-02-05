package com.ecommerce.services;

import com.ecommerce.dto.AddressDto;
import com.ecommerce.dto.AddressRequest;

import java.util.List;

public interface AddressService {
    AddressDto createAddress(AddressRequest request);

    AddressDto updateAddress(Long addressId, AddressRequest request);

    AddressDto getAddress(Long addressId);

    List<AddressDto> getAddressesByUser(Long userId);

    void deleteAddress(Long addressId);
}
