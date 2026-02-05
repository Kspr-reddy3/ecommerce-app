package com.ecommerce.services.impl;

import com.ecommerce.dto.AddressDto;
import com.ecommerce.dto.AddressRequest;
import com.ecommerce.entities.Address;
import com.ecommerce.entities.User;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.repositories.AddressRepository;
import com.ecommerce.repositories.UserRepository;
import com.ecommerce.services.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl  implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    public AddressDto createAddress(AddressRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Address address = Address.builder()
                .user(user)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .zipcode(request.getZipcode())
                .state(request.getState())
                .city(request.getCity())
                .street(request.getStreet())
                .build();

        addressRepository.save(address);

        return convert(address);
    }

    @Override
    public AddressDto updateAddress(Long addressId, AddressRequest request) {

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setZipcode(request.getZipcode());
        address.setState(request.getState());
        address.setCity(request.getCity());
        address.setStreet(request.getStreet());

        addressRepository.save(address);

        return convert(address);
    }

    @Override
    public AddressDto getAddress(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        return convert(address);
    }

    @Override
    public List<AddressDto> getAddressesByUser(Long userId) {
        return addressRepository.findByUserId(userId)
                .stream().map(this::convert)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAddress(Long addressId) {
        addressRepository.deleteById(addressId);
    }

    private AddressDto convert(Address address) {
        return AddressDto.builder()
                .id(address.getId())
                .userId(address.getUser().getId())
                .fullName(address.getFullName())
                .phone(address.getPhone())
                .zipcode(address.getZipcode())
                .state(address.getState())
                .city(address.getCity())
                .street(address.getStreet())
                .build();
    }
}
