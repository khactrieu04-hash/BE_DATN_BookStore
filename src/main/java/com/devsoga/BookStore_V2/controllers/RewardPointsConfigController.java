package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.dtos.requests.RewardPointsConfigRequest;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.RewardPointsConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/reward-config")
public class RewardPointsConfigController {

    @Autowired
    private RewardPointsConfigService rewardPointsConfigService;

    @GetMapping("/{code}")
    public BaseRespone getByCode(@PathVariable("code") String code) {
        return rewardPointsConfigService.getByCode(code);
    }

    @GetMapping("")
    public BaseRespone getAll() {
        return rewardPointsConfigService.getAll();
    }

    @PostMapping("/update/{code}")
    public BaseRespone update(@PathVariable("code") String code, @RequestBody RewardPointsConfigRequest req) {
        return rewardPointsConfigService.update(code, req);
    }

    @PostMapping("/create")
    public BaseRespone create(@RequestBody RewardPointsConfigRequest req) {
        return rewardPointsConfigService.create(req);
    }

    @PostMapping("/delete/{code}")
    public BaseRespone delete(@PathVariable("code") String code) {
        return rewardPointsConfigService.delete(code);
    }
}
