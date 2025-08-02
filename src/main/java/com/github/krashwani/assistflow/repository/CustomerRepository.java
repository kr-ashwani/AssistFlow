package com.github.krashwani.assistflow.repository;

import com.github.krashwani.assistflow.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer,String> {
        Customer findByAddress_Id(Long id);
}
