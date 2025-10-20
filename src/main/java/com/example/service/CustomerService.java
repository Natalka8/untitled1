package com.example.service;

import com.example.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDateTime;

public class CustomerService {

    private final EntityManager entityManager;

    public CustomerService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // 1. A method for creating a new buyer
    public Customer createNewCustomer(String firstName, String lastName, String email,
                                      Store store, Address address) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();

            Customer customer = new Customer();
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setEmail(email);
            customer.setStore(store);
            customer.setAddress(address);
            customer.setActive(true);
            customer.setCreateDate(LocalDateTime.now());
            customer.setLastUpdate(LocalDateTime.now());

            entityManager.persist(customer);
            transaction.commit();
            return customer;

        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to create customer", e);
        }
    }
}