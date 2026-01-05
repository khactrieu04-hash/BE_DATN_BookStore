package com.devsoga.BookStore_V2.services;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsoga.BookStore_V2.dtos.requests.CreateCommentRequest;
import com.devsoga.BookStore_V2.enties.CommentEntity;
import com.devsoga.BookStore_V2.repositories.CommentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService {

	private final CommentRepository commentRepository;

	private String generateCommentCode() {
		return "CMT" + Instant.now().toEpochMilli();
	}

	@Transactional
	public CommentEntity create(CreateCommentRequest req) {
		if (req.getProductCode() == null || req.getCustomerCode() == null || req.getContent() == null) {
			throw new IllegalArgumentException("productCode, customerCode and content are required");
		}

		CommentEntity c = new CommentEntity();
		c.setCommentCode(generateCommentCode());
		c.setCustomerName(req.getCustomerName());
		c.setProductCode(req.getProductCode());
		c.setCustomerCode(req.getCustomerCode());
		c.setContent(req.getContent());
		c.setParentCommentCode(req.getParentCommentCode());
		c.setStatus(true);
		// createdDate / updatedDate nếu BaseAuditable tự set thì không cần đụng
		return commentRepository.save(c);
	}

	public Optional<CommentEntity> findByCode(String commentCode) {
		return commentRepository.findByCommentCode(commentCode);
	}

	public List<CommentEntity> findByProduct(String productCode) {
		return commentRepository.findByProductCodeOrderByCreatedDateAsc(productCode);
	}

	public List<CommentEntity> findTopLevelByProduct(String productCode) {
		return commentRepository.findByProductCodeAndParentCommentCodeIsNullOrderByCreatedDateAsc(productCode);
	}

	public List<CommentEntity> findReplies(String parentCommentCode) {
		return commentRepository.findByParentCommentCodeOrderByCreatedDateAsc(parentCommentCode);
	}

	@Transactional
	public void deleteByCode(String commentCode) {
		commentRepository.findByCommentCode(commentCode).ifPresent(commentRepository::delete);
	}

	public List<CommentEntity> findAll() {
	    return commentRepository.findAllByOrderByCreatedDateDesc();
	}
}
