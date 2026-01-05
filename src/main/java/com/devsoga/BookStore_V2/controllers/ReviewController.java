package com.devsoga.BookStore_V2.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devsoga.BookStore_V2.dtos.requests.ReviewRequest;
import com.devsoga.BookStore_V2.dtos.responses.ReviewResponse;
import com.devsoga.BookStore_V2.enties.ProductCategoryEntity;
import com.devsoga.BookStore_V2.enties.ProductEntity;
import com.devsoga.BookStore_V2.enties.ReviewEntity;
import com.devsoga.BookStore_V2.services.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

	private final ReviewService reviewService;

	private ReviewResponse toResponse(ReviewEntity r) {
		ReviewResponse dto = new ReviewResponse();
		dto.setReviewCode(r.getReviewCode());
		dto.setProductCode(r.getProductCode());
		dto.setCustomerCode(r.getCustomerCode());
		dto.setRating(r.getRating());
		dto.setContent(r.getContent());
		dto.setIsVerifiedPurchase(r.getIsVerifiedPurchase());
		dto.setStatus(r.getStatus());
		dto.setCreatedDate(r.getCreatedDate());
		dto.setUpdatedDate(r.getUpdatedDate());
		if (r.getCustomerEntity() != null) {
			dto.setCustomerName(r.getCustomerEntity().getCustomerName());
		}

		ProductEntity p = r.getProductEntity();
		if (p != null) {
			ProductCategoryEntity c = p.getProductCategoryEntity();
			if (c != null) {
				dto.setCategoryCode(c.getCategoryCode());
				dto.setCategoryName(c.getCategoryName());
			}
		}
		return dto;
	}

	private List<ReviewResponse> toResponseList(List<ReviewEntity> list) {
		return list.stream().map(this::toResponse).toList();
	}

	// ====== GET ALL ======
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ReviewResponse>> getAll() {
		var entities = reviewService.findAll();
		return ResponseEntity.ok(toResponseList(entities));
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ReviewResponse> create(@RequestBody ReviewRequest req) {
		// map DTO -> Entity
		ReviewEntity entity = new ReviewEntity();
		entity.setProductCode(req.getProductCode());
		entity.setCustomerCode(req.getCustomerCode());
		entity.setRating(req.getRating());
		entity.setContent(req.getContent());

		var created = reviewService.create(entity);
		return ResponseEntity.created(URI.create("/v1/api/reviews/" + created.getReviewCode()))
				.body(toResponse(created));
	}

	@GetMapping(value = "/{reviewCode}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ReviewResponse> get(@PathVariable String reviewCode) {
		return reviewService.findByReviewCode(reviewCode).map(e -> ResponseEntity.ok(toResponse(e)))
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@GetMapping(value = "/product/{productCode}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ReviewResponse>> listByProduct(@PathVariable String productCode) {
		var entities = reviewService.findByProductCode(productCode);
		return ResponseEntity.ok(toResponseList(entities));
	}

	@PutMapping(value = "/{reviewCode}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ReviewResponse> update(@PathVariable String reviewCode, @RequestBody ReviewRequest req) {
		ReviewEntity updated = new ReviewEntity();
		updated.setRating(req.getRating());
		updated.setContent(req.getContent());
		// productCode, customerCode thường không cho đổi khi update

		return reviewService.update(reviewCode, updated).map(e -> ResponseEntity.ok(toResponse(e)))
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{reviewCode}")
	public ResponseEntity<Void> delete(@PathVariable String reviewCode) {
		reviewService.deleteByReviewCode(reviewCode);
		return ResponseEntity.noContent().build();
	}

	// ====== CAN REVIEW ======
	@GetMapping(value = { "/can-review", "/can-review/" }, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Boolean> canReview(@RequestParam String productCode, @RequestParam String customerCode) {
		return ResponseEntity.ok(reviewService.canReview(productCode, customerCode));
	}
}
