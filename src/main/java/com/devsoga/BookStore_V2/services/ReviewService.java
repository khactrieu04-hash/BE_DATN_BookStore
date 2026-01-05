package com.devsoga.BookStore_V2.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsoga.BookStore_V2.dtos.responses.ReviewResponse;
import com.devsoga.BookStore_V2.enties.ReviewEntity;
import com.devsoga.BookStore_V2.repositories.InvoiceDetailRepository;
import com.devsoga.BookStore_V2.repositories.ReviewRepository;
import com.devsoga.BookStore_V2.repositories.CustomerRepository;
import com.devsoga.BookStore_V2.repositories.RewardPointsConfigRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;

    // injected via Spring (not part of constructor lombok fields)
    @org.springframework.beans.factory.annotation.Autowired
    private CustomerRepository customerRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private RewardPointsConfigRepository rewardPointsConfigRepository;

    private String generateReviewCode() {
        long ts = System.currentTimeMillis();
        return "RV" + ts;
    }

    public boolean canReview(String productCode, String customerCode) {
        return invoiceDetailRepository
                .existsByProductEntity_ProductCodeAndOrderEntity_CustomerEntity_CustomerCodeAndOrderEntity_IsPaidTrue(
                        productCode, customerCode);
    }

    @Transactional
    public ReviewEntity create(ReviewEntity r) {
        // Allow anyone to create a review. Mark `isVerifiedPurchase` based on whether
        // the customer actually purchased the product, but do not block creation.
        boolean verified = canReview(r.getProductCode(), r.getCustomerCode());

        Optional<ReviewEntity> existing = reviewRepository
                .findByProductCodeAndCustomerCode(r.getProductCode(), r.getCustomerCode());

        if (existing.isPresent()) {
            ReviewEntity e = existing.get();
            e.setRating(r.getRating());
            e.setContent(r.getContent());
            e.setIsVerifiedPurchase(verified);
            e.setStatus("PUBLISHED");
            return reviewRepository.save(e);
        }

        if (r.getReviewCode() == null || r.getReviewCode().isBlank()) {
            r.setReviewCode(generateReviewCode());
        }

        r.setIsVerifiedPurchase(verified);
        r.setStatus("PUBLISHED");
        ReviewEntity saved = reviewRepository.save(r);

        // If this is a verified purchase review, award points for review (once)
        try {
            if (verified && saved.getCustomerCode() != null) {
                var custOpt = customerRepository.findByCustomerCode(saved.getCustomerCode());
                if (custOpt.isPresent()) {
                    var cust = custOpt.get();
                    Integer pointsToAdd = null;
                    try {
                        var optCfg = rewardPointsConfigRepository.findByRewardPointsConfigCode("DEFAULT_REWARD");
                        if (optCfg.isPresent()) pointsToAdd = optCfg.get().getPointsPerReview();
                    } catch (Exception ignored) {}
                    if (pointsToAdd == null) {
                        try {
                            var any = rewardPointsConfigRepository.findAll();
                            if (any != null && !any.isEmpty()) pointsToAdd = any.get(0).getPointsPerReview();
                        } catch (Exception ignored) {}
                    }
                    if (pointsToAdd == null) pointsToAdd = 5; // default fallback

                    Double current = cust.getPoints(); if (current == null) current = 0.0;
                    cust.setPoints(current + pointsToAdd.doubleValue());
                    try { customerRepository.save(cust); } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignore) {}

        return saved;
    }

    public Optional<ReviewEntity> findByReviewCode(String code) {
        return reviewRepository.findByReviewCode(code);
    }

    public List<ReviewEntity> findByProductCode(String productCode) {
        return reviewRepository.findByProductCode(productCode);
    }

    @Transactional
    public Optional<ReviewEntity> update(String reviewCode, ReviewEntity updated) {
        Optional<ReviewEntity> exist = reviewRepository.findByReviewCode(reviewCode);
        if (exist.isEmpty())
            return Optional.empty();

        ReviewEntity r = exist.get();
        r.setRating(updated.getRating());
        r.setContent(updated.getContent());
        r.setStatus(updated.getStatus());	
        reviewRepository.save(r);
        return Optional.of(r);
    }

    @Transactional
    public void deleteByReviewCode(String reviewCode) {
        reviewRepository.findByReviewCode(reviewCode).ifPresent(reviewRepository::delete);
    }

    public List<ReviewEntity> findAll() {
        return reviewRepository.findAllByOrderByCreatedDateDesc();
    }
    private ReviewResponse toResponse(ReviewEntity e) {
        ReviewResponse dto = new ReviewResponse();
        dto.setReviewCode(e.getReviewCode());
        dto.setProductCode(e.getProductCode());
        dto.setCustomerCode(e.getCustomerCode());
        dto.setRating(e.getRating());
        dto.setContent(e.getContent());
        dto.setIsVerifiedPurchase(e.getIsVerifiedPurchase());
        dto.setStatus(e.getStatus());

        if (e.getProductEntity() != null 
                && e.getProductEntity().getProductCategoryEntity() != null) {
            dto.setCategoryCode(
                e.getProductEntity().getProductCategoryEntity().getCategoryCode()
            );
            dto.setCategoryName(
                e.getProductEntity().getProductCategoryEntity().getCategoryName()
            );
        }
        return dto;
    }

    public List<ReviewResponse> findAllResponse() {
        return reviewRepository.findAllByOrderByCreatedDateDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

}
