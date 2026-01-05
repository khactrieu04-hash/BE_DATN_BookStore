package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.dtos.requests.PurchaseProposalRequest;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.PurchaseProposalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/purchase-proposals")
public class PurchaseProposalController {

    @Autowired
    private PurchaseProposalService purchaseProposalService;

    @GetMapping("")
    public BaseRespone getAll() {
        return purchaseProposalService.getAll();
    }

    @GetMapping("/{code}")
    public BaseRespone getByCode(@PathVariable String code) {
        return purchaseProposalService.getByCode(code);
    }

    @PostMapping("/create")
    public BaseRespone create(@RequestBody PurchaseProposalRequest req) {
        return purchaseProposalService.create(req);
    }

    @PostMapping("/update/{code}")
    public BaseRespone update(@PathVariable String code, @RequestBody PurchaseProposalRequest req) {
        return purchaseProposalService.update(code, req);
    }

    @PostMapping("/delete/{code}")
    public BaseRespone delete(@PathVariable String code) {
        return purchaseProposalService.delete(code);
    }

    // Delete a single detail from a proposal by proposalCode and detailCode
    @PostMapping("/delete-detail/{proposalCode}/{detailCode}")
    public BaseRespone deleteDetail(@PathVariable String proposalCode, @PathVariable String detailCode) {
        return purchaseProposalService.deleteDetail(proposalCode, detailCode);
    }

    @PostMapping("/approve/{code}")
    public BaseRespone approveByCode(@PathVariable String code) {
        return purchaseProposalService.approveByCode(code);
    }

    @PostMapping("/reject/{code}")
    public BaseRespone rejectByCode(@PathVariable String code, @RequestBody com.devsoga.BookStore_V2.dtos.requests.RejectRequest req) {
        return purchaseProposalService.rejectByCode(code, req.getReason());
    }
}
