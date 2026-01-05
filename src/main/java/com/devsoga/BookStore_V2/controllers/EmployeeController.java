// File: src/main/java/com/devsoga/BookStore_V2/controllers/EmployeeController.java
package com.devsoga.BookStore_V2.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.devsoga.BookStore_V2.enties.EmployeeEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/api/employees")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public BaseRespone create(@RequestBody EmployeeEntity employee) {
        try {
            EmployeeEntity created = employeeService.create(employee);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(201);
            resp.setMessage("Employee created successfully");
            resp.setData(created);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to create employee: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }

    @PutMapping("/{id}")
    public BaseRespone update(@PathVariable("id") Integer id,
                                                 @RequestBody EmployeeEntity employee) {
        try {
            EmployeeEntity updated = employeeService.update(id, employee);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Employee updated successfully");
            resp.setData(updated);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to update employee: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }

    @DeleteMapping("/{id}")
    public BaseRespone delete(@PathVariable("id") Integer id) {
        try {
            employeeService.delete(id);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Employee deleted successfully");
            resp.setData(null);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to delete employee: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }

    @GetMapping("/{id}")
    public BaseRespone getById(@PathVariable("id") Integer id) {
        try {
            EmployeeEntity emp = employeeService.getById(id);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Employee retrieved successfully");
            resp.setData(emp);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get employee: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }

    @GetMapping
    public BaseRespone getAll() {
        try {
            java.util.List<EmployeeEntity> list = employeeService.getAll();
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Employees retrieved successfully");
            resp.setData(list);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get employees: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }

    @GetMapping("/by-code")
    public BaseRespone getByCode(@RequestParam("code") String code) {
        try {
            EmployeeEntity emp = employeeService.getByCode(code);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Employee retrieved successfully");
            resp.setData(emp);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get employee by code: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }

    @GetMapping("/search")
    public BaseRespone searchByName(@RequestParam("name") String name) {
        try {
            java.util.List<EmployeeEntity> list = employeeService.searchByName(name);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Employees retrieved successfully");
            resp.setData(list);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to search employees: " + e.getMessage());
            resp.setData(null);
            return resp;
        }
    }
}
