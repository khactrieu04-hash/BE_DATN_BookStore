package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.RewardPointsConfigRequest;
import com.devsoga.BookStore_V2.dtos.responses.RewardPointsConfigResponse;
import com.devsoga.BookStore_V2.enties.RewardPointsConfigEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.RewardPointsConfigRepository;
import com.devsoga.BookStore_V2.services.RewardPointsConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RewardPointsConfigServiceImpl implements RewardPointsConfigService {

    @Autowired
    private RewardPointsConfigRepository repository;

    @Override
    public BaseRespone getByCode(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            Optional<RewardPointsConfigEntity> opt = repository.findByRewardPointsConfigCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Config not found");
                resp.setData(null);
                return resp;
            }
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(toResp(opt.get()));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch config: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone getAll() {
        BaseRespone resp = new BaseRespone();
        try {
            var list = repository.findAll();
            var data = list.stream().map(this::toResp).toList();
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(data);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch configs: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone create(RewardPointsConfigRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            if (req.getRewardPointsConfigCode() == null || req.getRewardPointsConfigCode().isBlank()) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("rewardPointsConfigCode is required");
                resp.setData(null);
                return resp;
            }
            if (repository.findByRewardPointsConfigCode(req.getRewardPointsConfigCode()).isPresent()) {
                resp.setStatusCode(HttpStatus.CONFLICT.value());
                resp.setMessage("Config code already exists");
                resp.setData(null);
                return resp;
            }
            RewardPointsConfigEntity e = new RewardPointsConfigEntity();
            e.setRewardPointsConfigCode(req.getRewardPointsConfigCode());
            e.setPointsPerOrder(req.getPointsPerOrder() == null ? 0 : req.getPointsPerOrder());
            e.setPointsPerReview(req.getPointsPerReview() == null ? 0 : req.getPointsPerReview());
            e.setCreatedDate(java.time.LocalDateTime.now());
            e.setUpdatedDate(java.time.LocalDateTime.now());
            RewardPointsConfigEntity saved = repository.save(e);
            resp.setStatusCode(HttpStatus.CREATED.value());
            resp.setMessage("Created");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to create config: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone update(String code, RewardPointsConfigRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            Optional<RewardPointsConfigEntity> opt = repository.findByRewardPointsConfigCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Config not found");
                resp.setData(null);
                return resp;
            }
            RewardPointsConfigEntity e = opt.get();
            if (req.getPointsPerOrder() != null) e.setPointsPerOrder(req.getPointsPerOrder());
            if (req.getPointsPerReview() != null) e.setPointsPerReview(req.getPointsPerReview());
            e.setUpdatedDate(LocalDateTime.now());
            RewardPointsConfigEntity saved = repository.save(e);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Updated");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update config: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    @Override
    public BaseRespone delete(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            Optional<RewardPointsConfigEntity> opt = repository.findByRewardPointsConfigCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Config not found");
                resp.setData(null);
                return resp;
            }
            repository.delete(opt.get());
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Deleted");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to delete config: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    private RewardPointsConfigResponse toResp(RewardPointsConfigEntity e) {
        if (e == null) return null;
        RewardPointsConfigResponse r = new RewardPointsConfigResponse();
        r.setId(e.getId());
        r.setRewardPointsConfigCode(e.getRewardPointsConfigCode());
        r.setPointsPerOrder(e.getPointsPerOrder());
        r.setPointsPerReview(e.getPointsPerReview());
        r.setCreatedDate(e.getCreatedDate());
        r.setUpdatedDate(e.getUpdatedDate());
        return r;
    }
}
