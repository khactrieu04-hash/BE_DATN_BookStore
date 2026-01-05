package com.devsoga.BookStore_V2.enties;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity(name = "purchase_proposal_detail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseProposalDetailEntity extends BaseAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "proposal_detail_code")
    private String proposalDetailCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_code", referencedColumnName = "product_code")
    private ProductEntity productEntity;

    @Column(name = "proposed_quantity")
    private Integer proposedQuantity;

    @Column(name = "import_price")
    private BigDecimal importPrice;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "current_stock")
    private Integer currentStock;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_code", referencedColumnName = "proposal_code")
    private PurchaseProposalEntity purchaseProposalEntity;
}
