package com.devsoga.BookStore_V2.enties;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "comment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentEntity extends BaseAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@Column(name = "comment_code", unique = true, nullable = false, length = 50)
	private String commentCode;

	@Column(name = "product_code", nullable = false, length = 50)
	private String productCode;

	@Column(name = "customer_code", nullable = false, length = 50)
	private String customerCode;

	@Column(name = "customer_name", length = 255)
	private String customerName;

	@Column(name = "content", columnDefinition = "TEXT", nullable = false)
	private String content;

	@Column(name = "status")
	private Boolean status = true;

	@Column(name = "parent_comment_code", length = 50)
	private String parentCommentCode;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_detail_code", referencedColumnName = "order_detail_code")
	@JsonIgnore
	private InvoiceDetailEntity orderDetailEntity;
}
