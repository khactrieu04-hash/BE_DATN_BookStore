package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.ShiftHistoryRequest;
import com.devsoga.BookStore_V2.dtos.responses.ShiftHistoryResponse;
import com.devsoga.BookStore_V2.enties.ShiftHistoryEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.ShiftHistoryRepository;
import com.devsoga.BookStore_V2.services.ShiftHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShiftHistoryServiceImpl implements ShiftHistoryService {

    @Autowired
    private ShiftHistoryRepository shiftHistoryRepository;

    @Override
    public BaseRespone create(ShiftHistoryRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            ShiftHistoryEntity e = new ShiftHistoryEntity();
            // Ensure shiftHistoryCode exists; generate if missing
            String code = req.getShiftHistoryCode();
            if (code == null || code.isBlank()) {
                code = "SH_" + System.currentTimeMillis();
            } else {
                // if provided but exists, return conflict
                if (shiftHistoryRepository.existsByShiftHistoryCode(code)) {
                    resp.setStatusCode(org.springframework.http.HttpStatus.CONFLICT.value());
                    resp.setMessage("shiftHistoryCode already exists");
                    resp.setData(null);
                    return resp;
                }
            }
            e.setShiftHistoryCode(code);
            e.setAccountCode(req.getAccountCode());
            e.setOpenTime(req.getOpenTime());
            e.setCloseTime(req.getCloseTime());
            e.setTotalOrders(req.getTotalOrders());
            e.setTotalAmount(req.getTotalAmount());
            e.setNotes(req.getNotes());
            e.setStatus(req.getStatus());
            ShiftHistoryEntity saved = shiftHistoryRepository.save(e);

            resp.setStatusCode(HttpStatus.CREATED.value());
            resp.setMessage("Created");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to create shift: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone getAll() {
        BaseRespone resp = new BaseRespone();
        try {
            List<ShiftHistoryEntity> list = shiftHistoryRepository.findAll();
            List<ShiftHistoryResponse> data = list.stream().map(this::toResp).collect(Collectors.toList());
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(data);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch shifts: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone getByCode(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = shiftHistoryRepository.findByShiftHistoryCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Shift not found");
                resp.setData(null);
                return resp;
            }
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(toResp(opt.get()));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch shift: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone update(String shiftHistoryCode, ShiftHistoryRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = shiftHistoryRepository.findByShiftHistoryCode(shiftHistoryCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Shift not found");
                resp.setData(null);
                return resp;
            }
            ShiftHistoryEntity e = opt.get();
            if (req.getAccountCode() != null) e.setAccountCode(req.getAccountCode());
            if (req.getOpenTime() != null) e.setOpenTime(req.getOpenTime());
            if (req.getCloseTime() != null) e.setCloseTime(req.getCloseTime());
            if (req.getTotalOrders() != null) e.setTotalOrders(req.getTotalOrders());
            if (req.getTotalAmount() != null) e.setTotalAmount(req.getTotalAmount());
            if (req.getNotes() != null) e.setNotes(req.getNotes());
            if (req.getStatus() != null) e.setStatus(req.getStatus());
            ShiftHistoryEntity saved = shiftHistoryRepository.save(e);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Updated");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update shift: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone delete(String shiftHistoryCode) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = shiftHistoryRepository.findByShiftHistoryCode(shiftHistoryCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Shift not found");
                resp.setData(null);
                return resp;
            }
            shiftHistoryRepository.delete(opt.get());
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Deleted");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to delete shift: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    

    private ShiftHistoryResponse toResp(ShiftHistoryEntity e) {
        if (e == null) return null;
        ShiftHistoryResponse r = new ShiftHistoryResponse();
        r.setId(e.getId());
        r.setShiftHistoryCode(e.getShiftHistoryCode());
        r.setAccountCode(e.getAccountCode());
        r.setOpenTime(e.getOpenTime());
        r.setCloseTime(e.getCloseTime());
        r.setTotalOrders(e.getTotalOrders());
        r.setTotalAmount(e.getTotalAmount());
        r.setNotes(e.getNotes());
        r.setStatus(e.getStatus());
        return r;
    }
}
