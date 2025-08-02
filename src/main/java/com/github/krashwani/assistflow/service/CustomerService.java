package com.github.krashwani.assistflow.service;

import com.github.krashwani.assistflow.dto.AddressDTO;
import com.github.krashwani.assistflow.dto.CustomerDTO;
import java.util.Optional;

public interface CustomerService {

    public String createCustomer(CustomerDTO customerDTO);
    public Optional<CustomerDTO> getCustomerById(String customerId);
    public void updateCustomerAddress(String customerId, AddressDTO addressDTO);
}

