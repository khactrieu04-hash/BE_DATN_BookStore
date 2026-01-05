package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.dtos.requests.ShiftHistoryRequest;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.ShiftHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/shifts")
public class ShiftHistoryController {

    @Autowired
    private ShiftHistoryService shiftHistoryService;

    @GetMapping("")
    public BaseRespone getAll() {
        return shiftHistoryService.getAll();
    }

    @GetMapping("/{code}")
    public BaseRespone getByCode(@PathVariable("code") String code) {
        return shiftHistoryService.getByCode(code);
    }

    @PostMapping("/create")
    public BaseRespone create(@RequestBody ShiftHistoryRequest req) {
        return shiftHistoryService.create(req);
    }

    @PostMapping("/update/{code}")
    public BaseRespone update(@PathVariable("code") String code, @RequestBody ShiftHistoryRequest req) {
        return shiftHistoryService.update(code, req);
    }

    @PostMapping("/delete/{code}")
    public BaseRespone delete(@PathVariable("code") String code) {
        return shiftHistoryService.delete(code);
    }
}
