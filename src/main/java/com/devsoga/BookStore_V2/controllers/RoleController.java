// File: src/main/java/com/devsoga/BookStore_V2/controllers/RoleController.java
package com.devsoga.BookStore_V2.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.devsoga.BookStore_V2.enties.RoleEntity;
import com.devsoga.BookStore_V2.services.RoleService;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/api/roles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    public BaseRespone create(@RequestBody RoleEntity role) {
        try {
            RoleEntity created = roleService.create(role);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Role created successfully");
            resp.setData(created);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to create role: " + e.getMessage());
            return resp;
        }
    }

    @PutMapping("/{id}")
    public BaseRespone update(@PathVariable("id") Integer id,
                                             @RequestBody RoleEntity role) {
        try {
            RoleEntity updated = roleService.update(id, role);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Role updated successfully");
            resp.setData(updated);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to update role: " + e.getMessage());
            return resp;
        }
    }

    @DeleteMapping("/{id}")
    public BaseRespone delete(@PathVariable("id") Integer id) {
        try {
            roleService.delete(id);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Role deleted (status=false) successfully");
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to delete role: " + e.getMessage());
            return resp;
        }
    }

    @GetMapping("/{id}")
    public BaseRespone getById(@PathVariable("id") Integer id) {
        try {
            RoleEntity role = roleService.getById(id);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Role retrieved successfully");
            resp.setData(role);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get role: " + e.getMessage());
            return resp;
        }
    }

    @GetMapping
    public BaseRespone getAll() {
        try {
            List<RoleEntity> roles = roleService.getAll();
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Roles retrieved successfully");
            resp.setData(roles);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get roles: " + e.getMessage());
            return resp;
        }
    }

    @GetMapping("/by-code")
    public BaseRespone getByCode(@RequestParam("code") String code) {
        try {
            RoleEntity role = roleService.getByCode(code);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Role retrieved successfully");
            resp.setData(role);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get role by code: " + e.getMessage());
            return resp;
        }
    }

    @GetMapping("/by-name")
    public BaseRespone getByName(@RequestParam("name") String name) {
        try {
            RoleEntity role = roleService.getByName(name);
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(200);
            resp.setMessage("Role retrieved successfully");
            resp.setData(role);
            return resp;
        } catch (Exception e) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(500);
            resp.setMessage("Failed to get role by name: " + e.getMessage());
            return resp;
        }
    }
}
