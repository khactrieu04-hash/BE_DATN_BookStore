package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.dtos.requests.ReturnExchangeRequest;
import com.devsoga.BookStore_V2.dtos.responses.ReturnExchangeResponse;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.ReturnExchangeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/api/return-exchanges")
public class ReturnExchangeController {

    private final ReturnExchangeService service;

    public ReturnExchangeController(ReturnExchangeService service) {
        this.service = service;
    }

    @GetMapping
    public BaseRespone getAll() {
        return service.getAll();
    }

    @GetMapping("/{code}")
    public BaseRespone getByCode(@PathVariable String code) {
        return service.getByCode(code);
    }

    @PostMapping("/create")
    public BaseRespone create(@RequestBody ReturnExchangeRequest req) {
        return service.create(req);
    }

    @PostMapping("/update/{code}")
    public BaseRespone update(@PathVariable("code") String code, @RequestBody ReturnExchangeRequest req) {
        if (req == null) req = new ReturnExchangeRequest();
        req.setReturnExchangeCode(code);
        return service.update(req);
    }

    @PostMapping("/delete/{code}")
    public BaseRespone delete(@PathVariable("code") String code) {
        if (code == null || code.isBlank()) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
            resp.setMessage("returnExchangeCode is required");
            resp.setData(null);
            return resp;
        }
        return service.deleteByCode(code);
    }
}
