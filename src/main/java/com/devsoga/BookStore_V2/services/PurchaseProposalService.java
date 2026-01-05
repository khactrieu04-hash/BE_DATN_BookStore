package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.PurchaseProposalDetailRequest;
import com.devsoga.BookStore_V2.dtos.requests.PurchaseProposalRequest;
import com.devsoga.BookStore_V2.dtos.responses.PurchaseProposalDetailResponse;
import com.devsoga.BookStore_V2.dtos.responses.PurchaseProposalResponse;
import com.devsoga.BookStore_V2.enties.PurchaseProposalDetailEntity;
import com.devsoga.BookStore_V2.enties.PurchaseProposalEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.PurchaseProposalDetailRepository;
import com.devsoga.BookStore_V2.repositories.PurchaseProposalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PurchaseProposalService {

    @Autowired
    private PurchaseProposalRepository purchaseProposalRepository;

    @Autowired
    private PurchaseProposalDetailRepository purchaseProposalDetailRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.EmployeeRepository employeeRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.SupplierRepository supplierRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.ProductRepository productRepository;

    public BaseRespone getAll() {
        BaseRespone resp = new BaseRespone();
        try {
            List<PurchaseProposalEntity> list = purchaseProposalRepository.findAll();
            List<PurchaseProposalResponse> data = list.stream().map(this::toResp).collect(Collectors.toList());
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(data);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getByCode(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            Optional<PurchaseProposalEntity> opt = purchaseProposalRepository.findByProposalCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(toResp(opt.get()));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone create(PurchaseProposalRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            PurchaseProposalEntity e = new PurchaseProposalEntity();
            e.setProposalCode(req.getProposalCode());
            e.setStatus(req.getStatus() == null ? "PENDING" : req.getStatus());
            e.setTotalAmount(req.getTotalAmount());
            e.setDescription(req.getDescription());
            e.setReason(req.getReason());

            if (req.getEmployeeCode() != null) {
                var empOpt = employeeRepository.findByEmployeeCode(req.getEmployeeCode());
                if (empOpt.isEmpty()) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Employee not found: " + req.getEmployeeCode());
                    resp.setData(null);
                    return resp;
                }
                e.setEmployeeEntity(empOpt.get());
            }

            if (req.getSupplierCode() != null) {
                var supOpt = supplierRepository.findBySupplierCode(req.getSupplierCode());
                if (supOpt.isEmpty()) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Supplier not found: " + req.getSupplierCode());
                    resp.setData(null);
                    return resp;
                }
                e.setSupplierEntity(supOpt.get());
            }

            if (req.getDetails() != null && !req.getDetails().isEmpty()) {
                List<PurchaseProposalDetailEntity> details = req.getDetails().stream().map(d -> mapDetailRequestToEntity(d, e)).collect(Collectors.toList());
                e.setPurchaseProposalDetailList(details);
            }

            PurchaseProposalEntity saved = purchaseProposalRepository.save(e);
            resp.setStatusCode(HttpStatus.CREATED.value());
            resp.setMessage("Created");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone update(String code, PurchaseProposalRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = purchaseProposalRepository.findByProposalCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            PurchaseProposalEntity e = opt.get();
            if (req.getProposalCode() != null) e.setProposalCode(req.getProposalCode());
            if (req.getStatus() != null) e.setStatus(req.getStatus());
            if (req.getReason() != null) e.setReason(req.getReason());
            if (req.getTotalAmount() != null) e.setTotalAmount(req.getTotalAmount());
            if (req.getDescription() != null) e.setDescription(req.getDescription());

            if (req.getEmployeeCode() != null) {
                var empOpt = employeeRepository.findByEmployeeCode(req.getEmployeeCode());
                if (empOpt.isEmpty()) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Employee not found: " + req.getEmployeeCode());
                    resp.setData(null);
                    return resp;
                }
                e.setEmployeeEntity(empOpt.get());
            }

            if (req.getSupplierCode() != null) {
                var supOpt = supplierRepository.findBySupplierCode(req.getSupplierCode());
                if (supOpt.isEmpty()) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Supplier not found: " + req.getSupplierCode());
                    resp.setData(null);
                    return resp;
                }
                e.setSupplierEntity(supOpt.get());
            }

            if (req.getDetails() != null) {
                List<PurchaseProposalDetailEntity> existing = e.getPurchaseProposalDetailList();
                if (existing == null) existing = new java.util.ArrayList<>();

                java.util.Map<String, PurchaseProposalDetailEntity> existingByCode = existing.stream()
                        .filter(d -> d.getProposalDetailCode() != null)
                        .collect(Collectors.toMap(PurchaseProposalDetailEntity::getProposalDetailCode, d -> d));

                java.util.Set<String> reqCodes = req.getDetails().stream()
                        .map(PurchaseProposalDetailRequest::getProposalDetailCode)
                        .filter(java.util.Objects::nonNull)
                        .collect(Collectors.toSet());

                List<PurchaseProposalDetailEntity> orphaned = existing.stream()
                        .filter(d -> d.getProposalDetailCode() == null || !reqCodes.contains(d.getProposalDetailCode()))
                        .collect(Collectors.toList());
                if (!orphaned.isEmpty()) {
                    purchaseProposalDetailRepository.deleteAll(orphaned);
                    existing.removeAll(orphaned);
                }

                List<PurchaseProposalDetailEntity> finalList = new java.util.ArrayList<>();
                for (var d : req.getDetails()) {
                    String c = d.getProposalDetailCode();
                    PurchaseProposalDetailEntity de;
                    if (c != null && existingByCode.containsKey(c)) {
                        de = existingByCode.get(c);
                        de.setProposedQuantity(d.getProposedQuantity());
                        de.setImportPrice(d.getProposedPrice());
                        de.setCurrentStock(d.getCurrentStock());
                        de.setTotalAmount(de.getImportPrice() == null ? null : de.getImportPrice().multiply(new java.math.BigDecimal(de.getProposedQuantity() == null ? 0 : de.getProposedQuantity())));
                        if (d.getProductCode() != null) {
                            var pOpt = productRepository.findByProductCode(d.getProductCode());
                            if (pOpt.isEmpty()) throw new RuntimeException("Product not found: " + d.getProductCode());
                            de.setProductEntity(pOpt.get());
                        }
                    } else {
                        de = mapDetailRequestToEntity(d, e);
                    }
                    de.setPurchaseProposalEntity(e);
                    finalList.add(de);
                }

                existing.clear();
                existing.addAll(finalList);
                e.setPurchaseProposalDetailList(existing);
            }

            PurchaseProposalEntity saved = purchaseProposalRepository.save(e);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Updated");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone delete(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = purchaseProposalRepository.findByProposalCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            PurchaseProposalEntity e = opt.get();
            e.setStatus("DELETED");
            purchaseProposalRepository.save(e);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Deleted (soft)");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone approveByCode(String code) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = purchaseProposalRepository.findByProposalCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            PurchaseProposalEntity e = opt.get();
            e.setStatus("APPROVED");
            purchaseProposalRepository.save(e);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Approved");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone rejectByCode(String code, String reason) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = purchaseProposalRepository.findByProposalCode(code);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Not found");
                resp.setData(null);
                return resp;
            }
            PurchaseProposalEntity e = opt.get();
            e.setStatus("REJECTED");
            e.setReason(reason);
            purchaseProposalRepository.save(e);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Rejected");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone deleteDetail(String proposalCode, String proposalDetailCode) {
        BaseRespone resp = new BaseRespone();
        try {
            if (proposalDetailCode == null || proposalDetailCode.isBlank()) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("proposalDetailCode is required");
                resp.setData(null);
                return resp;
            }
            var detailOpt = purchaseProposalDetailRepository.findByProposalDetailCode(proposalDetailCode);
            if (detailOpt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Proposal detail not found: " + proposalDetailCode);
                resp.setData(null);
                return resp;
            }
            PurchaseProposalDetailEntity detail = detailOpt.get();
            PurchaseProposalEntity parent = detail.getPurchaseProposalEntity();
            if (parent == null || parent.getProposalCode() == null || !parent.getProposalCode().equals(proposalCode)) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("Detail does not belong to proposal: " + proposalCode);
                resp.setData(null);
                return resp;
            }

            purchaseProposalDetailRepository.delete(detail);
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Detail deleted");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    private PurchaseProposalResponse toResp(PurchaseProposalEntity e) {
        if (e == null) return null;
        PurchaseProposalResponse r = new PurchaseProposalResponse();
        r.setId(e.getId());
        r.setProposalCode(e.getProposalCode());
        r.setStatus(e.getStatus());
        r.setTotalAmount(e.getTotalAmount());
        r.setDescription(e.getDescription());
        if (e.getEmployeeEntity() != null) r.setEmployeeCode(e.getEmployeeEntity().getEmployeeCode());
        if (e.getSupplierEntity() != null) r.setSupplierCode(e.getSupplierEntity().getSupplierCode());
        if (e.getPurchaseProposalDetailList() != null) {
            List<PurchaseProposalDetailResponse> details = e.getPurchaseProposalDetailList().stream().map(d -> {
                PurchaseProposalDetailResponse dr = new PurchaseProposalDetailResponse();
                dr.setId(d.getId());
                dr.setProposalDetailCode(d.getProposalDetailCode());
                dr.setProposedQuantity(d.getProposedQuantity());
                dr.setProposedPrice(d.getImportPrice());
                dr.setCurrentStock(d.getCurrentStock());
                try { dr.setCreatedDate(d.getCreatedDate()); } catch (Exception ignore) {}
                if (d.getProductEntity() != null) dr.setProductCode(d.getProductEntity().getProductCode());
                return dr;
            }).collect(Collectors.toList());
            r.setDetails(details);
        }
        try { r.setCreatedDate(e.getCreatedDate()); } catch (Exception ignore) {}
        if (e.getReason() != null) r.setReason(e.getReason());
        return r;
    }

    private PurchaseProposalDetailEntity mapDetailRequestToEntity(PurchaseProposalDetailRequest d, PurchaseProposalEntity parent) {
        PurchaseProposalDetailEntity de = new PurchaseProposalDetailEntity();
        de.setProposalDetailCode(d.getProposalDetailCode());
        de.setProposedQuantity(d.getProposedQuantity());
        de.setImportPrice(d.getProposedPrice());
        de.setCurrentStock(d.getCurrentStock());
        if (d.getProductCode() != null) {
            var pOpt = productRepository.findByProductCode(d.getProductCode());
            if (pOpt.isEmpty()) throw new RuntimeException("Product not found: " + d.getProductCode());
            de.setProductEntity(pOpt.get());
        }
        de.setPurchaseProposalEntity(parent);
        if (d.getProposedPrice() != null && d.getProposedQuantity() != null) {
            de.setTotalAmount(d.getProposedPrice().multiply(new java.math.BigDecimal(d.getProposedQuantity())));
        }
        return de;
    }
}
