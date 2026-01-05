package com.devsoga.BookStore_V2.controllers;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsoga.BookStore_V2.dtos.requests.CreateCommentRequest;
import com.devsoga.BookStore_V2.enties.CommentEntity;
import com.devsoga.BookStore_V2.services.CommentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/api/comments")
@RequiredArgsConstructor
public class CommentController {

	private final CommentService commentService;
	private final SimpMessagingTemplate messagingTemplate;

	@GetMapping
	public ResponseEntity<List<CommentEntity>> getAll() {
		return ResponseEntity.ok(commentService.findAll());
	}

	@PostMapping
	public ResponseEntity<CommentEntity> create(@RequestBody CreateCommentRequest req) {

		CommentEntity saved = commentService.create(req);

		messagingTemplate.convertAndSend("/topic/comments/" + saved.getProductCode(), saved);

		return ResponseEntity.created(URI.create("/v1/api/comments/" + saved.getCommentCode())).body(saved);
	}

	@GetMapping("/{commentCode}")
	public ResponseEntity<CommentEntity> get(@PathVariable String commentCode) {
		Optional<CommentEntity> c = commentService.findByCode(commentCode);
		return c.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	@GetMapping("/product/{productCode}")
	public ResponseEntity<List<CommentEntity>> listByProduct(@PathVariable String productCode) {
		return ResponseEntity.ok(commentService.findByProduct(productCode));
	}

	@GetMapping("/replies/{parentCommentCode}")
	public ResponseEntity<List<CommentEntity>> listReplies(@PathVariable String parentCommentCode) {
		return ResponseEntity.ok(commentService.findReplies(parentCommentCode));
	}

	@DeleteMapping("/{commentCode}")
	public ResponseEntity<Void> delete(@PathVariable String commentCode) {
		commentService.deleteByCode(commentCode);
		return ResponseEntity.noContent().build();
	}
}
