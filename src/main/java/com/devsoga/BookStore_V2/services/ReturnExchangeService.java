package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.ReturnExchangeRequest;
import com.devsoga.BookStore_V2.dtos.responses.ReturnExchangeResponse;
import com.devsoga.BookStore_V2.enties.ReturnExchange;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.ReturnExchangeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReturnExchangeService {

    @Autowired
    private ReturnExchangeRepository repo;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.InvoiceRepository invoiceRepository;

    public BaseRespone createOrUpdate(ReturnExchangeRequest req) {
        // keep for backwards compatibility
        ReturnExchange entity = repo.findByReturnExchangeCode(req.getReturnExchangeCode()).orElse(null);
        if (entity == null) {
            return create(req);
        }
        return update(req);
    }

    public BaseRespone create(ReturnExchangeRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            if (req.getReturnExchangeCode() == null || req.getReturnExchangeCode().isBlank()) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("returnExchangeCode is required");
                resp.setData(null);
                return resp;
            }
            // fail if already exists
            if (repo.findByReturnExchangeCode(req.getReturnExchangeCode()).isPresent()) {
                resp.setStatusCode(HttpStatus.CONFLICT.value());
                resp.setMessage("returnExchangeCode already exists");
                resp.setData(null);
                return resp;
            }

            ReturnExchange entity = new ReturnExchange();
            entity.setReturnExchangeCode(req.getReturnExchangeCode());
            entity.setReason(req.getReason());
            entity.setStatus(req.getStatus() == null ? Boolean.TRUE : req.getStatus());
            entity.setOrderCode(req.getOrderCode());

            ReturnExchange saved = repo.save(entity);

            // if status is true and order exists, update order status to returned_succeeded
            updateOrderStatus(saved);

            resp.setStatusCode(HttpStatus.CREATED.value());
            resp.setMessage("Created");
            resp.setData(toResp(saved));
        } catch (Exception e) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to create return exchange: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone update(ReturnExchangeRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            if (req.getReturnExchangeCode() == null || req.getReturnExchangeCode().isBlank()) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("returnExchangeCode is required");
                resp.setData(null);
                return resp;
            }

            ReturnExchange entity = repo.findByReturnExchangeCode(req.getReturnExchangeCode()).orElse(null);
            if (entity == null) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }

            entity.setReason(req.getReason());
            entity.setStatus(req.getStatus() == null ? entity.getStatus() : req.getStatus());
            entity.setOrderCode(req.getOrderCode());

            ReturnExchange saved = repo.save(entity);

            // if status is true and order exists, update order status to returned_succeeded
            updateOrderStatus(saved);

            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Updated");
            resp.setData(toResp(saved));
        } catch (Exception e) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update return exchange: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getAll() {
        BaseRespone resp = new BaseRespone();
        try {
            List<ReturnExchangeResponse> data = repo.findAll().stream().map(this::toResp).collect(Collectors.toList());
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(data);
        } catch (Exception e) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch return exchanges: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getByCode(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            ReturnExchange entity = repo.findByReturnExchangeCode(code).orElse(null);
            if (entity == null) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(toResp(entity));
        } catch (Exception e) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone deleteByCode(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            ReturnExchange existing = repo.findByReturnExchangeCode(code).orElse(null);
            if (existing == null) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            // soft delete: set status to false and save
            existing.setStatus(Boolean.FALSE);
            ReturnExchange saved = repo.save(existing);

            // if this return is tied to an order, mark the order as returned_succeeded
            try {
                if (saved.getOrderCode() != null && !saved.getOrderCode().isBlank()) {
                    var invoiceOpt = invoiceRepository.findByOrderCode(saved.getOrderCode());
                    if (invoiceOpt.isPresent()) {
                        var invoice = invoiceOpt.get();
                        invoice.setOrderStatus("returned_succeeded");
                        invoiceRepository.save(invoice);
                    }
                }
            } catch (Exception ignore) {
                // don't fail the operation if order update fails
            }

            ReturnExchangeResponse deleted = toResp(saved);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Deleted (soft)");
            resp.setData(deleted);
        } catch (Exception e) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to delete: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    private ReturnExchangeResponse toResp(ReturnExchange e) {
        if (e == null) return null;
        ReturnExchangeResponse r = new ReturnExchangeResponse();
        r.setId(e.getId());
        r.setReturnExchangeCode(e.getReturnExchangeCode());
        r.setReason(e.getReason());
        r.setStatus(e.getStatus());
        r.setOrderCode(e.getOrderCode());
        try { r.setCreatedDate(e.getCreatedDate()); } catch (Exception ignore) {}
        try { r.setUpdatedDate(e.getUpdatedDate()); } catch (Exception ignore) {}
        return r;
    }

    private void updateOrderStatus(ReturnExchange returnExchange) {
        try {
            if (returnExchange.getStatus() == Boolean.TRUE && 
                returnExchange.getOrderCode() != null && 
                !returnExchange.getOrderCode().isBlank()) {
                var invoiceOpt = invoiceRepository.findByOrderCode(returnExchange.getOrderCode());
                if (invoiceOpt.isPresent()) {
                    var invoice = invoiceOpt.get();
                    invoice.setOrderStatus("returned_succeeded");
                    invoiceRepository.save(invoice);
                }
            }
        } catch (Exception ignore) {
            // don't fail the operation if order update fails
        }
    }
}
