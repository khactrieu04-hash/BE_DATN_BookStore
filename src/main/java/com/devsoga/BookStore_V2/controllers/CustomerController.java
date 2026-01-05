package com.devsoga.BookStore_V2.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.devsoga.BookStore_V2.enties.CustomerEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.CustomerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/api/customers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // cho phép Flutter/React call thoải mái
public class CustomerController {

    private final CustomerService customerService;

    // ============= CREATE =============
    @PostMapping
    public BaseRespone create(@RequestBody CustomerEntity customer) {
        try {
            CustomerEntity created = customerService.create(customer);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customer created successfully");
            resp.setData(created);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to create customer: " + e.getMessage());
            return resp;
        }
    }

    // ============= UPDATE =============
    @PutMapping("/{id}")
    public BaseRespone update(
            @PathVariable Integer id,
            @RequestBody CustomerEntity customer) {
        try {
            CustomerEntity updated = customerService.update(id, customer);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customer updated successfully");
            resp.setData(updated);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to update customer: " + e.getMessage());
            return resp;
        }
    }

    // ============= DELETE =============
    @DeleteMapping("/{id}")
    public BaseRespone delete(@PathVariable Integer id) {
        try {
            customerService.delete(id);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customer deleted successfully");
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to delete customer: " + e.getMessage());
            return resp;
        }
    }

    // ============= GET ONE BY ID =============
    @GetMapping("/{id}")
    public BaseRespone getById(@PathVariable Integer id) {
        try {
            CustomerEntity customer = customerService.getById(id);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customer retrieved successfully");
            resp.setData(customer);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get customer: " + e.getMessage());
            return resp;
        }
    }

    // ============= GET ALL =============
    @GetMapping
    public BaseRespone getAll() {
        try {
            List<CustomerEntity> customers = customerService.getAll();
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customers retrieved successfully");
            resp.setData(customers);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get customers: " + e.getMessage());
            return resp;
        }
    }

    // ============= GET BY customer_code =============
    // /v1/api/customers/by-code?code=CUS001
    @GetMapping("/by-code")
    public BaseRespone getByCode(@RequestParam("code") String code) {
        try {
            CustomerEntity customer = customerService.getByCode(code);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customer retrieved successfully");
            resp.setData(customer);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get customer by code: " + e.getMessage());
            return resp;
        }
    }

    // ============= GET BY PHONE OR EMAIL =============
    // /v1/api/customers/by-contact/0901234567
    // /v1/api/customers/by-contact/someone@example.com
    @GetMapping("/by-contact/{contact}")
    public BaseRespone getByContact(@PathVariable String contact) {
        try {
            if (contact == null || contact.trim().isEmpty()) {
                BaseRespone resp = new BaseRespone();
                resp.setStatusCode(400);
                resp.setMessage("Contact information is required");
                return resp;
            }

            String trimmedContact = contact.trim();
            List<CustomerEntity> customers;
            
            // Detect if contact is email (contains @) or phone number
            if (trimmedContact.contains("@")) {
                customers = customerService.getByEmail(trimmedContact);
            } else {
                customers = customerService.getByPhone(trimmedContact);
            }
            
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customers retrieved successfully");
            resp.setData(customers);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get customers: " + e.getMessage());
            return resp;
        }
    }

    // ============= SEARCH BY NAME =============
    // /v1/api/customers/search?name=trung
    @GetMapping("/search")
    public BaseRespone searchByName(@RequestParam("name") String name) {
        try {
            List<CustomerEntity> customers = customerService.searchByName(name);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Customers retrieved successfully");
            resp.setData(customers);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to search customers: " + e.getMessage());
            return resp;
        }
    }
}
