package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.OrderRequest;
import com.devsoga.BookStore_V2.dtos.responses.OrderRespone;
import com.devsoga.BookStore_V2.dtos.responses.OrderDetailRespone;
import com.devsoga.BookStore_V2.enties.InvoiceDetailEntity;
import com.devsoga.BookStore_V2.enties.InvoiceEntity;
import com.devsoga.BookStore_V2.enties.ProductEntity;
import com.devsoga.BookStore_V2.enties.CustomerEntity;
import com.devsoga.BookStore_V2.enties.EmployeeEntity;

import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.InvoiceRepository;
import com.devsoga.BookStore_V2.repositories.ProductRepository;
import com.devsoga.BookStore_V2.repositories.PriceHistoryRepository;
import com.devsoga.BookStore_V2.repositories.CustomerRepository;
import com.devsoga.BookStore_V2.repositories.RewardPointsConfigRepository;
import com.devsoga.BookStore_V2.repositories.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.PromotionRepository promotionRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RewardPointsConfigRepository rewardPointsConfigRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.CartRepository cartRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.PurchaseOrderDetailRepository purchaseOrderDetailRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.InvoiceDetailRepository invoiceDetailRepository;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.CouponRepository couponRepository;

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private com.devsoga.BookStore_V2.repositories.InventoryRepository inventoryRepository;

    // =================== CREATE ORDER ===================

    @Transactional
    public BaseRespone createOrder(OrderRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            if (req.getCustomerCode() == null || req.getDetails() == null || req.getDetails().isEmpty()) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("customerCode and details are required");
                resp.setData(null);
                return resp;
            }

            CustomerEntity customer = customerRepository.findByCustomerCode(req.getCustomerCode()).orElse(null);
            if (customer == null) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Customer not found");
                resp.setData(null);
                return resp;
            }

            EmployeeEntity employee = null;
            if (req.getEmployeeCode() != null) {
                employee = employeeRepository.findByEmployeeCode(req.getEmployeeCode()).orElse(null);
            }

            InvoiceEntity inv = new InvoiceEntity();
            String orderCode = "ORD_" + System.currentTimeMillis();
            inv.setOrderCode(orderCode);

            // determine order type
            InvoiceEntity.OrderType chosenType;
            try {
                chosenType = InvoiceEntity.OrderType.valueOf(req.getOrderType());
                inv.setOrderType(chosenType);
            } catch (Exception ex) {
                chosenType = InvoiceEntity.OrderType.Offline;
                inv.setOrderType(chosenType);
            }

            // payment method
            try {
                inv.setPaymentMethod(InvoiceEntity.PaymentMethod.valueOf(req.getPaymentMethod()));
            } catch (Exception ex) {
                inv.setPaymentMethod(InvoiceEntity.PaymentMethod.QR);
            }

            // set order status (trạng thái nghiệp vụ của đơn)
            if (req.getOrderStatus() != null && !req.getOrderStatus().isBlank()) {
                inv.setOrderStatus(req.getOrderStatus());
            } else {
                if (chosenType == InvoiceEntity.OrderType.Offline) {
                    inv.setOrderStatus("confirmed");   // tại quầy: xác nhận & thanh toán tại chỗ
                } else {
                    inv.setOrderStatus("pending");     // online: chờ xử lý
                }
            }

            // set isPaid (trạng thái thanh toán) – KHÔNG ghi "paid" vào orderStatus nữa
            if (req.getIsPaid() != null) {
                inv.setIsPaid(req.getIsPaid());
            } else if (req.getPaymentStatus() != null && !req.getPaymentStatus().isBlank()) {
                inv.setIsPaid("paid".equalsIgnoreCase(req.getPaymentStatus()));
            } else {
                // default: offline = đã thanh toán, online = chưa
                inv.setIsPaid(chosenType == InvoiceEntity.OrderType.Offline ? Boolean.TRUE : Boolean.FALSE);
            }

            inv.setCustomerEntity(customer);
            if (employee != null) inv.setEmployeeEntity(employee);
            inv.setDiscount(req.getDiscount());

            inv.setNote(req.getNote());
            inv.setAddress(req.getAddress());
            inv.setPhoneNumber(req.getPhoneNumber());

            List<InvoiceDetailEntity> details = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            BigDecimal sumLineDiscounts = BigDecimal.ZERO;
            int idx = 1;

            // aggregate requested quantities per product to validate inventory availability
            java.util.Map<String, Integer> requestedByProduct = new java.util.HashMap<>();
            for (com.devsoga.BookStore_V2.dtos.requests.OrderDetailRequest d : req.getDetails()) {
                if (d.getProductCode() == null || d.getQuantity() == null) continue;
                requestedByProduct.merge(d.getProductCode(), Math.max(1, d.getQuantity()), Integer::sum);
            }

            // check inventory
            java.util.List<String> insufficient = new java.util.ArrayList<>();
            for (var entry : requestedByProduct.entrySet()) {
                String pcode = entry.getKey();
                int need = entry.getValue();
                Integer available = inventoryRepository.findTotalQuantityByProductCode(pcode);
                if (available == null) available = 0;
                if (available < need) {
                    insufficient.add(pcode + " (need=" + need + ", available=" + available + ")");
                }
            }
            if (!insufficient.isEmpty()) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("Insufficient inventory for products: " + String.join(", ", insufficient));
                resp.setData(null);
                return resp;
            }

            // build details
            for (com.devsoga.BookStore_V2.dtos.requests.OrderDetailRequest d : req.getDetails()) {
                if (d.getProductCode() == null || d.getQuantity() == null) continue;
                ProductEntity prod = productRepository.findByProductCode(d.getProductCode()).orElse(null);
                if (prod == null) continue;
                BigDecimal unitPrice = priceHistoryRepository.findLatestActivePriceByProductCode(prod.getProductCode()).orElse(BigDecimal.ZERO);
                int qty = Math.max(1, d.getQuantity());
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));

                String appliedPromoCode = null;
                BigDecimal promotionValue = BigDecimal.ZERO;
                BigDecimal lineDiscount = BigDecimal.ZERO;
                BigDecimal finalUnitPrice = unitPrice;

                try {
                    String reqPromo = d.getPromotionCode();
                    com.devsoga.BookStore_V2.enties.PromotionEntity promo = null;
                    if (reqPromo != null && !reqPromo.isBlank()) {
                        promo = promotionRepository.findByPromotionCode(reqPromo).orElse(null);
                    }
                    if (promo == null && prod.getPromotionCode() != null) {
                        promo = promotionRepository.findByPromotionCode(prod.getPromotionCode()).orElse(null);
                    }
                    if (promo != null && promo.getPromotionTypeEntity() != null && promo.getValue() != null) {
                        promotionValue = promo.getValue();
                        appliedPromoCode = promo.getPromotionCode();

                        if (promotionValue.compareTo(BigDecimal.ONE) < 0) {
                            BigDecimal discountPerUnit = unitPrice.multiply(promotionValue);
                            finalUnitPrice = unitPrice.subtract(discountPerUnit);
                            lineDiscount = discountPerUnit.multiply(BigDecimal.valueOf(qty));
                        } else {
                            finalUnitPrice = unitPrice.subtract(promotionValue);
                            if (finalUnitPrice.compareTo(BigDecimal.ZERO) < 0) {
                                finalUnitPrice = BigDecimal.ZERO;
                            }
                            lineDiscount = promotionValue.multiply(BigDecimal.valueOf(qty));
                        }
                    }
                } catch (Exception ignore) {
                    promotionValue = BigDecimal.ZERO;
                    finalUnitPrice = unitPrice;
                }

                InvoiceDetailEntity det = new InvoiceDetailEntity();
                det.setOrderDetailCode("OD_" + System.currentTimeMillis() + "_" + (idx++));
                det.setProductEntity(prod);
                det.setQuantity(qty);
                det.setUnitPrice(unitPrice);
                det.setTotalAmount(lineTotal);
                det.setPromotionCode(appliedPromoCode);
                det.setDiscountValue(promotionValue);
                det.setFinalPrice(finalUnitPrice.multiply(BigDecimal.valueOf(qty)));
                det.setOrderEntity(inv);
                details.add(det);

                total = total.add(lineTotal);
                sumLineDiscounts = sumLineDiscounts.add(lineDiscount);
            }

            inv.setTotalAmount(total);

            // ======= order-level discounts (giữ nguyên) =======
            BigDecimal promotionCustomerRaw = BigDecimal.ZERO;

            if (req.getPromotionCustomerValue() != null) {
                promotionCustomerRaw = req.getPromotionCustomerValue();
                inv.setPromotionCustomerCode(req.getPromotionCustomerCode());
            } else if (req.getPromotionCustomerCode() != null && !req.getPromotionCustomerCode().isBlank()) {
                var customerPromo = promotionRepository.findByPromotionCode(req.getPromotionCustomerCode()).orElse(null);
                if (customerPromo != null && customerPromo.getPromotionTypeEntity() != null && customerPromo.getValue() != null) {
                    promotionCustomerRaw = customerPromo.getValue();
                    inv.setPromotionCustomerCode(req.getPromotionCustomerCode());
                }
            } else if (customer != null && customer.getCustomerTypeEntity() != null && customer.getCustomerTypeEntity().getPromotionCode() != null) {
                var customerPromo = promotionRepository.findByPromotionCode(customer.getCustomerTypeEntity().getPromotionCode()).orElse(null);
                if (customerPromo != null && customerPromo.getPromotionTypeEntity() != null && customerPromo.getValue() != null) {
                    promotionCustomerRaw = customerPromo.getValue();
                }
            }

            BigDecimal couponRaw = BigDecimal.ZERO;

            if (req.getCouponDiscountValue() != null) {
                couponRaw = req.getCouponDiscountValue();
                inv.setCouponCode(req.getCouponCode());
            } else if (req.getCouponCode() != null && !req.getCouponCode().isBlank()) {
                com.devsoga.BookStore_V2.enties.CouponEntity coupon = couponRepository.findByCouponCode(req.getCouponCode()).orElse(null);
                if (coupon == null) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Coupon not found");
                    resp.setData(null);
                    return resp;
                }
                java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
                boolean inRange = coupon.getStartDate().before(coupon.getEndDate()) && coupon.getStartDate().before(now) && coupon.getEndDate().after(now);
                if (!coupon.getStatus() || !inRange) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Coupon is not valid or already used");
                    resp.setData(null);
                    return resp;
                }
                if (coupon.getPromotionTypeEntity() != null && coupon.getValue() != null) {
                    couponRaw = coupon.getValue();
                    inv.setCouponCode(req.getCouponCode());
                }
            }

            inv.setPromotionCustomerValue(promotionCustomerRaw);
            inv.setCouponDiscountValue(couponRaw);
            if (inv.getPromotionCustomerCode() == null && req.getPromotionCustomerCode() != null)
                inv.setPromotionCustomerCode(req.getPromotionCustomerCode());
            if (inv.getCouponCode() == null && req.getCouponCode() != null)
                inv.setCouponCode(req.getCouponCode());

            BigDecimal manualDiscount = req.getDiscount() == null ? BigDecimal.ZERO : req.getDiscount();
            inv.setDiscount(manualDiscount);

            BigDecimal totalAmountFromDetails = BigDecimal.ZERO;
            for (InvoiceDetailEntity detail : details) {
                totalAmountFromDetails = totalAmountFromDetails.add(detail.getFinalPrice() == null ? BigDecimal.ZERO : detail.getFinalPrice());
            }
            inv.setTotalAmount(totalAmountFromDetails);

            BigDecimal finalAmount = totalAmountFromDetails;

            if (promotionCustomerRaw.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal customerDiscount = totalAmountFromDetails.multiply(promotionCustomerRaw);
                finalAmount = totalAmountFromDetails.subtract(customerDiscount);
            }

            if (chosenType == InvoiceEntity.OrderType.Offline) {
                if (manualDiscount.compareTo(BigDecimal.ZERO) > 0) {
                    if (manualDiscount.compareTo(BigDecimal.ONE) < 0) {
                        BigDecimal manualDiscountAmount = finalAmount.multiply(manualDiscount);
                        finalAmount = finalAmount.subtract(manualDiscountAmount);
                    } else {
                        finalAmount = finalAmount.subtract(manualDiscount);
                    }
                }
            } else {
                if (couponRaw.compareTo(BigDecimal.ZERO) > 0) {
                    if (couponRaw.compareTo(BigDecimal.ONE) < 0) {
                        BigDecimal couponDiscount = finalAmount.multiply(couponRaw);
                        finalAmount = finalAmount.subtract(couponDiscount);
                    } else {
                        finalAmount = finalAmount.subtract(couponRaw);
                    }
                }
            }

            if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
                finalAmount = BigDecimal.ZERO;
            }

            inv.setFinalAmount(finalAmount);
            inv.setOrderDetailList(details);

            InvoiceEntity saved = invoiceRepository.save(inv);

            // If order created already in `confirmed` state, award points (createOrder didn't award before)
            try {
                String newStatus = saved.getOrderStatus();
                if (newStatus != null && "confirmed".equalsIgnoreCase(newStatus)) {
                    var cust = saved.getCustomerEntity();
                    if (cust != null) {
                        Integer pointsToAdd = null;
                        try {
                            var optCfg = rewardPointsConfigRepository.findByRewardPointsConfigCode("DEFAULT_REWARD");
                            if (optCfg.isPresent()) pointsToAdd = optCfg.get().getPointsPerOrder();
                        } catch (Exception ignored) {}
                        if (pointsToAdd == null) {
                            try {
                                var any = rewardPointsConfigRepository.findAll();
                                if (any != null && !any.isEmpty()) pointsToAdd = any.get(0).getPointsPerOrder();
                            } catch (Exception ignored) {}
                        }
                        if (pointsToAdd == null) pointsToAdd = 5;

                        Double current = cust.getPoints();
                        if (current == null) current = 0.0;
                        cust.setPoints(current + pointsToAdd.doubleValue());
                        try { customerRepository.save(cust); } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignore) {}

            // mark coupon used
            try {
                if (req.getCouponCode() != null && !req.getCouponCode().isBlank()) {
                    var cpOpt = couponRepository.findByCouponCode(req.getCouponCode());
                    if (cpOpt.isPresent()) {
                        var cp = cpOpt.get();
                        if (cp.getStatus()) {
                            cp.setStatus(false);
                            couponRepository.save(cp);
                        }
                    }
                }
            } catch (Exception ignore) {}

            // clear cart
            try {
                java.util.List<com.devsoga.BookStore_V2.enties.CartEntity> carts = cartRepository.findByCustomerEntity_CustomerCode(customer.getCustomerCode());
                if (carts != null && !carts.isEmpty()) {
                    cartRepository.deleteAll(carts);
                }
            } catch (Exception ignore) {}

            // update inventory (FIFO)
            try {
                for (var entry : requestedByProduct.entrySet()) {
                    updateQuantitySoldForProduct(entry.getKey(), entry.getValue());
                }
            } catch (Exception ignore) {}

            OrderRespone out = toResp(saved);
            try {
                out.setPromotionCustomerCode(saved.getPromotionCustomerCode());
                out.setPromotionCustomerValue(saved.getPromotionCustomerValue());
                out.setCouponCode(saved.getCouponCode());
                out.setCouponDiscountValue(saved.getCouponDiscountValue());
            } catch (Exception ignore) {}

            resp.setStatusCode(HttpStatus.CREATED.value());
            resp.setMessage("Order created");
            resp.setData(out);
        } catch (Exception e) {
            try {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            } catch (Exception ignore) {}
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to create order: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    // =================== READ ORDERS ===================

    public BaseRespone getAll() {
        BaseRespone resp = new BaseRespone();
        try {
            List<InvoiceEntity> invoices = invoiceRepository.findAll();
            List<OrderRespone> out = invoices.stream().map(this::toResp).collect(Collectors.toList());
            resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
            resp.setMessage("OK");
            resp.setData(out);
        } catch (Exception e) {
            resp.setStatusCode(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to get orders: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getByCode(String orderCode) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = invoiceRepository.findByOrderCode(orderCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order not found");
                resp.setData(null);
                return resp;
            }
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(toResp(opt.get()));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch order: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getByCustomerCode(String customerCode) {
        BaseRespone resp = new BaseRespone();
        try {
            if (customerCode == null || customerCode.isBlank()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST.value());
                resp.setMessage("customerCode is required");
                resp.setData(null);
                return resp;
            }
            var list = invoiceRepository.findByCustomerEntity_CustomerCode(customerCode);
            if (list == null || list.isEmpty()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.NOT_FOUND.value());
                resp.setMessage("No orders found for customer");
                resp.setData(null);
                return resp;
            }
            List<OrderRespone> out = new java.util.ArrayList<>();
            for (var inv : list) {
                out.add(toResp(inv));
            }
            resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(out);
        } catch (Exception ex) {
            resp.setStatusCode(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch orders: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getByDateRange(String from, String to) {
        BaseRespone resp = new BaseRespone();
        try {
            if ((from == null || from.isBlank()) || (to == null || to.isBlank())) {
                resp.setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST.value());
                resp.setMessage("from and to parameters are required");
                resp.setData(null);
                return resp;
            }

            java.time.LocalDateTime start;
            java.time.LocalDateTime end;
            try {
                // Try parse full datetime first
                start = java.time.LocalDateTime.parse(from);
            } catch (Exception ex) {
                // Try parse date only
                var d = java.time.LocalDate.parse(from);
                start = d.atStartOfDay();
            }
            try {
                end = java.time.LocalDateTime.parse(to);
            } catch (Exception ex) {
                var d = java.time.LocalDate.parse(to);
                // end of day
                end = d.atTime(23, 59, 59, 999_999_999);
            }

            var list = invoiceRepository.findByCreatedDateBetween(start, end);
            if (list == null || list.isEmpty()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.NOT_FOUND.value());
                resp.setMessage("No orders found in the specified range");
                resp.setData(null);
                return resp;
            }
            List<OrderRespone> out = new java.util.ArrayList<>();
            for (var inv : list) out.add(toResp(inv));
            resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(out);
        } catch (Exception ex) {
            resp.setStatusCode(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch orders by date range: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone update(String orderCode, OrderRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = invoiceRepository.findByOrderCode(orderCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order not found");
                resp.setData(null);
                return resp;
            }
            InvoiceEntity inv = opt.get();
            // capture previous status BEFORE applying any changes (important for awarding points on transition)
            String previousStatus = inv.getOrderStatus();
            if (req.getNote() != null) inv.setNote(req.getNote());
            if (req.getAddress() != null) inv.setAddress(req.getAddress());
            if (req.getPhoneNumber() != null) inv.setPhoneNumber(req.getPhoneNumber());
            if (req.getDiscount() != null) inv.setDiscount(req.getDiscount());

            if (req.getEmployeeCode() != null) {
                var emp = employeeRepository.findByEmployeeCode(req.getEmployeeCode()).orElse(null);
                if (emp != null) inv.setEmployeeEntity(emp);
            }

            if (req.getOrderType() != null) {
                try {
                    inv.setOrderType(InvoiceEntity.OrderType.valueOf(req.getOrderType()));
                } catch (Exception ignored) {}
            }

            // xử lý orderStatus -> vẫn là trạng thái đơn, không bị ghi "paid" nữa
            if (req.getOrderStatus() != null && !req.getOrderStatus().isBlank()) {
                inv.setOrderStatus(req.getOrderStatus());

                // nếu chuyển sang delivered / received / completed thì auto isPaid = true
                if (isDeliveredLike(req.getOrderStatus())) {
                    inv.setIsPaid(Boolean.TRUE);
                }
            }

            // cho phép FE gửi trực tiếp paymentStatus -> map sang isPaid
            if (req.getPaymentStatus() != null && !req.getPaymentStatus().isBlank()) {
                if ("paid".equalsIgnoreCase(req.getPaymentStatus())) {
                    inv.setIsPaid(Boolean.TRUE);
                } else if ("pending".equalsIgnoreCase(req.getPaymentStatus())) {
                    inv.setIsPaid(Boolean.FALSE);
                }
            }

            // cho phép chỉnh thẳng isPaid
            if (req.getIsPaid() != null) {
                inv.setIsPaid(req.getIsPaid());
            }

            if (req.getPaymentMethod() != null) {
                try {
                    inv.setPaymentMethod(InvoiceEntity.PaymentMethod.valueOf(req.getPaymentMethod()));
                } catch (Exception ignored) {}
            }

            if (req.getCouponCode() != null && !req.getCouponCode().isBlank()) {
                var coupon = couponRepository.findByCouponCode(req.getCouponCode()).orElse(null);
                if (coupon == null) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Coupon not found");
                    resp.setData(null);
                    return resp;
                }
                java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
                boolean inRange = coupon.getStartDate().before(coupon.getEndDate()) && coupon.getStartDate().before(now) && coupon.getEndDate().after(now);
                if (!coupon.getStatus() || !inRange) {
                    resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                    resp.setMessage("Coupon is not valid or already used");
                    resp.setData(null);
                    return resp;
                }
                inv.setCouponDiscountValue(coupon.getValue());
                inv.setCouponCode(req.getCouponCode());
                try {
                    coupon.setStatus(false);
                    couponRepository.save(coupon);
                } catch (Exception ignore) {}
            }

            if (req.getPromotionCustomerCode() != null && !req.getPromotionCustomerCode().isBlank()) {
                var custPromo = promotionRepository.findByPromotionCode(req.getPromotionCustomerCode()).orElse(null);
                if (custPromo != null && custPromo.getPromotionTypeEntity() != null && custPromo.getValue() != null) {
                    inv.setPromotionCustomerValue(custPromo.getValue());
                    inv.setPromotionCustomerCode(req.getPromotionCustomerCode());
                }
            }

            InvoiceEntity saved = invoiceRepository.save(inv);

            // If status transitioned to confirmed, award points
            try {
                String newStatus = saved.getOrderStatus();
                if ((previousStatus == null || !"confirmed".equalsIgnoreCase(previousStatus))
                        && newStatus != null && "confirmed".equalsIgnoreCase(newStatus)) {
                    var cust = saved.getCustomerEntity();
                    if (cust != null) {
                        Integer pointsToAdd = null;
                        try {
                            var optCfg = rewardPointsConfigRepository.findByRewardPointsConfigCode("DEFAULT_REWARD");
                            if (optCfg.isPresent()) pointsToAdd = optCfg.get().getPointsPerOrder();
                        } catch (Exception ignored) {}
                        if (pointsToAdd == null) {
                            try {
                                var any = rewardPointsConfigRepository.findAll();
                                if (any != null && !any.isEmpty()) pointsToAdd = any.get(0).getPointsPerOrder();
                            } catch (Exception ignored) {}
                        }
                        if (pointsToAdd == null) pointsToAdd = 10; // fallback default when no config exists

                        Double current = cust.getPoints();
                        if (current == null) current = 0.0;
                        cust.setPoints(current + pointsToAdd.doubleValue());
                        try { customerRepository.save(cust); } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignore) {}

            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Updated");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update order: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone updateIsPaid(String orderCode, Boolean isPaid) {
        BaseRespone resp = new BaseRespone();
        try {
            if (orderCode == null || orderCode.isBlank()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST.value());
                resp.setMessage("orderCode is required");
                resp.setData(null);
                return resp;
            }
            var opt = invoiceRepository.findByOrderCode(orderCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order not found");
                resp.setData(null);
                return resp;
            }
            InvoiceEntity inv = opt.get();
            // capture previous status BEFORE applying changes
            String previousStatus = inv.getOrderStatus();
            if (isPaid == null) isPaid = Boolean.TRUE; // default to true when not provided
            inv.setIsPaid(isPaid);
            // If marking paid, you may want to update order status accordingly (optional)
            if (isPaid && (inv.getOrderStatus() == null || inv.getOrderStatus().equalsIgnoreCase("pending"))) {
                inv.setOrderStatus("confirmed");
            }
            InvoiceEntity saved = invoiceRepository.save(inv);

            try {
                String newStatus = saved.getOrderStatus();
                if ((previousStatus == null || !"confirmed".equalsIgnoreCase(previousStatus))
                        && newStatus != null && "confirmed".equalsIgnoreCase(newStatus)) {
                    var cust = saved.getCustomerEntity();
                    if (cust != null) {
                        Integer pointsToAdd = null;
                        try {
                            var optCfg = rewardPointsConfigRepository.findByRewardPointsConfigCode("DEFAULT");
                            if (optCfg.isPresent()) pointsToAdd = optCfg.get().getPointsPerOrder();
                        } catch (Exception ignored) {}
                        if (pointsToAdd == null) {
                            try {
                                var any = rewardPointsConfigRepository.findAll();
                                if (any != null && !any.isEmpty()) pointsToAdd = any.get(0).getPointsPerOrder();
                            } catch (Exception ignored) {}
                        }
                        if (pointsToAdd == null) pointsToAdd = 5; // fallback default when no config exists

                        Double current = cust.getPoints();
                        if (current == null) current = 0.0;
                        cust.setPoints(current + pointsToAdd.doubleValue());
                        try { customerRepository.save(cust); } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignore) {}

            resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
            resp.setMessage("Order payment status updated");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update payment status: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    /**
     * Update only the isPaid flag on the order without modifying orderStatus.
     * Used for payment gateway callbacks (e.g., VNPay) where we only want to mark
     * the order as paid and not change the status.
     */
    public BaseRespone updateIsPaidOnly(String orderCode, Boolean isPaid) {
        BaseRespone resp = new BaseRespone();
        try {
            if (orderCode == null || orderCode.isBlank()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST.value());
                resp.setMessage("orderCode is required");
                resp.setData(null);
                return resp;
            }
            var opt = invoiceRepository.findByOrderCode(orderCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order not found");
                resp.setData(null);
                return resp;
            }
            InvoiceEntity inv = opt.get();
            // capture previous isPaid to avoid double-awarding
            Boolean previousIsPaid = inv.getIsPaid() == null ? Boolean.FALSE : inv.getIsPaid();
            if (isPaid == null) isPaid = Boolean.TRUE; // default to true when not provided
            inv.setIsPaid(isPaid);
            InvoiceEntity saved = invoiceRepository.save(inv);

            // award points if we just marked the order as paid (and it wasn't before)
            try {
                if ((previousIsPaid == null || !previousIsPaid) && saved.getIsPaid() != null && saved.getIsPaid()) {
                    var cust = saved.getCustomerEntity();
                    if (cust != null) {
                        Integer pointsToAdd = null;
                        try { var optCfg = rewardPointsConfigRepository.findByRewardPointsConfigCode("DEFAULT_REWARD"); if (optCfg.isPresent()) pointsToAdd = optCfg.get().getPointsPerOrder(); } catch (Exception ignored) {}
                        if (pointsToAdd == null) {
                            try { var any = rewardPointsConfigRepository.findAll(); if (any != null && !any.isEmpty()) pointsToAdd = any.get(0).getPointsPerOrder(); } catch (Exception ignored) {}
                        }
                        if (pointsToAdd == null) pointsToAdd = 5;

                        Double current = cust.getPoints(); if (current == null) current = 0.0;
                        cust.setPoints(current + pointsToAdd.doubleValue());
                        try { customerRepository.save(cust); } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignore) {}
            resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
            resp.setMessage("Order isPaid updated");
            resp.setData(toResp(saved));
        } catch (Exception ex) {
            resp.setStatusCode(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update payment status: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone getDetails(String orderCode) {
        BaseRespone resp = new BaseRespone();
        try {
            var list = invoiceDetailRepository.findByOrderEntity_OrderCode(orderCode);
            List<OrderDetailRespone> out = new java.util.ArrayList<>();
            if (list != null) {
                for (var d : list) {
                    OrderDetailRespone od = new OrderDetailRespone();
                    od.setOrderDetailCode(d.getOrderDetailCode());
                    if (d.getProductEntity() != null) od.setProductCode(d.getProductEntity().getProductCode());
                    od.setQuantity(d.getQuantity());
                    od.setUnitPrice(d.getUnitPrice());
                    od.setTotalAmount(d.getTotalAmount());
                    out.add(od);
                }
            }
            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Success");
            resp.setData(out);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to fetch details: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone createDetail(String orderCode, com.devsoga.BookStore_V2.dtos.requests.OrderDetailRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = invoiceRepository.findByOrderCode(orderCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order not found");
                resp.setData(null);
                return resp;
            }
            InvoiceEntity inv = opt.get();
            if (req.getProductCode() == null || req.getQuantity() == null) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("productCode and quantity are required");
                resp.setData(null);
                return resp;
            }
            ProductEntity prod = productRepository.findByProductCode(req.getProductCode()).orElse(null);
            if (prod == null) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Product not found");
                resp.setData(null);
                return resp;
            }
            java.math.BigDecimal unitPrice = priceHistoryRepository.findLatestActivePriceByProductCode(prod.getProductCode()).orElse(java.math.BigDecimal.ZERO);
            int qty = Math.max(1, req.getQuantity());
            java.math.BigDecimal lineTotal = unitPrice.multiply(java.math.BigDecimal.valueOf(qty));

            String appliedPromoCode = null;
            java.math.BigDecimal promotionValue = java.math.BigDecimal.ZERO;
            java.math.BigDecimal finalUnitPrice = unitPrice;

            try {
                String reqPromo = req.getPromotionCode();
                com.devsoga.BookStore_V2.enties.PromotionEntity promo = null;
                if (reqPromo != null && !reqPromo.isBlank())
                    promo = promotionRepository.findByPromotionCode(reqPromo).orElse(null);
                if (promo == null && prod.getPromotionCode() != null)
                    promo = promotionRepository.findByPromotionCode(prod.getPromotionCode()).orElse(null);
                if (promo != null && promo.getPromotionTypeEntity() != null && promo.getValue() != null) {
                    promotionValue = promo.getValue();
                    appliedPromoCode = promo.getPromotionCode();

                    if (promotionValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                        java.math.BigDecimal discountPerUnit = unitPrice.multiply(promotionValue);
                        finalUnitPrice = unitPrice.subtract(discountPerUnit);
                    } else {
                        finalUnitPrice = unitPrice.subtract(promotionValue);
                        if (finalUnitPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
                            finalUnitPrice = java.math.BigDecimal.ZERO;
                        }
                    }
                }
            } catch (Exception ignore) {
                promotionValue = java.math.BigDecimal.ZERO;
                finalUnitPrice = unitPrice;
            }

            InvoiceDetailEntity det = new InvoiceDetailEntity();
            det.setOrderDetailCode("OD_" + System.currentTimeMillis());
            det.setProductEntity(prod);
            det.setQuantity(qty);
            det.setUnitPrice(unitPrice);
            det.setTotalAmount(lineTotal);
            det.setPromotionCode(appliedPromoCode);
            det.setDiscountValue(promotionValue);
            det.setFinalPrice(finalUnitPrice.multiply(java.math.BigDecimal.valueOf(qty)));
            det.setOrderEntity(inv);

            invoiceDetailRepository.save(det);

            var all = invoiceDetailRepository.findByOrderEntity_OrderCode(orderCode);
            java.math.BigDecimal sumFinalPrices = java.math.BigDecimal.ZERO;
            if (all != null) {
                for (var it : all) {
                    sumFinalPrices = sumFinalPrices.add(it.getFinalPrice() == null ? java.math.BigDecimal.ZERO : it.getFinalPrice());
                }
            }

            inv.setTotalAmount(sumFinalPrices);

            java.math.BigDecimal finalAmount = sumFinalPrices;

            java.math.BigDecimal customerPromoValue = inv.getPromotionCustomerValue() == null ? java.math.BigDecimal.ZERO : inv.getPromotionCustomerValue();
            if (customerPromoValue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                if (customerPromoValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                    java.math.BigDecimal customerDiscount = finalAmount.multiply(customerPromoValue);
                    finalAmount = finalAmount.subtract(customerDiscount);
                } else {
                    finalAmount = finalAmount.subtract(customerPromoValue);
                }
            }

            java.math.BigDecimal couponValue = inv.getCouponDiscountValue() == null ? java.math.BigDecimal.ZERO : inv.getCouponDiscountValue();
            if (couponValue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                if (couponValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                    java.math.BigDecimal couponDiscount = finalAmount.multiply(couponValue);
                    finalAmount = finalAmount.subtract(couponDiscount);
                } else {
                    finalAmount = finalAmount.subtract(couponValue);
                }
            }

            java.math.BigDecimal manualDiscountValue = inv.getDiscount() == null ? java.math.BigDecimal.ZERO : inv.getDiscount();
            if (manualDiscountValue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                if (manualDiscountValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                    java.math.BigDecimal manualDiscountAmount = finalAmount.multiply(manualDiscountValue);
                    finalAmount = finalAmount.subtract(manualDiscountAmount);
                } else {
                    finalAmount = finalAmount.subtract(manualDiscountValue);
                }
            }

            if (finalAmount.compareTo(java.math.BigDecimal.ZERO) < 0) finalAmount = java.math.BigDecimal.ZERO;
            inv.setFinalAmount(finalAmount);
            invoiceRepository.save(inv);

            resp.setStatusCode(HttpStatus.CREATED.value());
            resp.setMessage("Detail added");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to create detail: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone updateDetail(String orderCode, String detailCode, com.devsoga.BookStore_V2.dtos.requests.OrderDetailRequest req) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = invoiceDetailRepository.findByOrderDetailCode(detailCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order detail not found");
                resp.setData(null);
                return resp;
            }
            InvoiceDetailEntity det = opt.get();
            if (det.getOrderEntity() == null || det.getOrderEntity().getOrderCode() == null || !det.getOrderEntity().getOrderCode().equals(orderCode)) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("Detail does not belong to order");
                resp.setData(null);
                return resp;
            }

            if (req.getQuantity() != null) det.setQuantity(Math.max(1, req.getQuantity()));
            if (req.getProductCode() != null) {
                ProductEntity p = productRepository.findByProductCode(req.getProductCode()).orElse(null);
                if (p != null) det.setProductEntity(p);
            }

            if (det.getProductEntity() != null) {
                java.math.BigDecimal unitPrice = priceHistoryRepository.findLatestActivePriceByProductCode(det.getProductEntity().getProductCode()).orElse(java.math.BigDecimal.ZERO);
                det.setUnitPrice(unitPrice);
                det.setTotalAmount(unitPrice.multiply(java.math.BigDecimal.valueOf(det.getQuantity() == null ? 1 : det.getQuantity())));
            }

            try {
                String reqPromo = req.getPromotionCode();
                com.devsoga.BookStore_V2.enties.PromotionEntity promo = null;
                if (reqPromo != null && !reqPromo.isBlank())
                    promo = promotionRepository.findByPromotionCode(reqPromo).orElse(null);
                if (promo == null && det.getProductEntity() != null && det.getProductEntity().getPromotionCode() != null)
                    promo = promotionRepository.findByPromotionCode(det.getProductEntity().getPromotionCode()).orElse(null);

                java.math.BigDecimal promotionValue = java.math.BigDecimal.ZERO;
                java.math.BigDecimal finalUnitPrice = det.getUnitPrice();
                String applied = null;

                if (promo != null && promo.getPromotionTypeEntity() != null && promo.getValue() != null) {
                    promotionValue = promo.getValue();
                    applied = promo.getPromotionCode();

                    if (promotionValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                        java.math.BigDecimal discountPerUnit = det.getUnitPrice().multiply(promotionValue);
                        finalUnitPrice = det.getUnitPrice().subtract(discountPerUnit);
                    } else {
                        finalUnitPrice = det.getUnitPrice().subtract(promotionValue);
                        if (finalUnitPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
                            finalUnitPrice = java.math.BigDecimal.ZERO;
                        }
                    }
                }

                det.setPromotionCode(applied);
                det.setDiscountValue(promotionValue);
                det.setFinalPrice(finalUnitPrice.multiply(java.math.BigDecimal.valueOf(det.getQuantity() == null ? 1 : det.getQuantity())));
            } catch (Exception ignore) {
                det.setDiscountValue(java.math.BigDecimal.ZERO);
                det.setFinalPrice(det.getTotalAmount());
            }
            invoiceDetailRepository.save(det);

            InvoiceEntity inv = det.getOrderEntity();
            var all = invoiceDetailRepository.findByOrderEntity_OrderCode(orderCode);
            java.math.BigDecimal sumFinalPrices = java.math.BigDecimal.ZERO;
            if (all != null) {
                for (var it : all) {
                    sumFinalPrices = sumFinalPrices.add(it.getFinalPrice() == null ? java.math.BigDecimal.ZERO : it.getFinalPrice());
                }
            }
            inv.setTotalAmount(sumFinalPrices);

            java.math.BigDecimal customerPromoValue = inv.getPromotionCustomerValue() == null ? java.math.BigDecimal.ZERO : inv.getPromotionCustomerValue();
            java.math.BigDecimal couponValue = inv.getCouponDiscountValue() == null ? java.math.BigDecimal.ZERO : inv.getCouponDiscountValue();
            java.math.BigDecimal manualDiscountValue = inv.getDiscount() == null ? java.math.BigDecimal.ZERO : inv.getDiscount();

            java.math.BigDecimal finalAmount = sumFinalPrices;

            if (customerPromoValue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                if (customerPromoValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                    java.math.BigDecimal discountAmount = finalAmount.multiply(customerPromoValue);
                    finalAmount = finalAmount.subtract(discountAmount);
                } else {
                    finalAmount = finalAmount.subtract(customerPromoValue);
                }
            }

            if (couponValue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                if (couponValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                    java.math.BigDecimal discountAmount = finalAmount.multiply(couponValue);
                    finalAmount = finalAmount.subtract(discountAmount);
                } else {
                    finalAmount = finalAmount.subtract(couponValue);
                }
            }

            if (manualDiscountValue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                if (manualDiscountValue.compareTo(java.math.BigDecimal.ONE) < 0) {
                    java.math.BigDecimal discountAmount = finalAmount.multiply(manualDiscountValue);
                    finalAmount = finalAmount.subtract(discountAmount);
                } else {
                    finalAmount = finalAmount.subtract(manualDiscountValue);
                }
            }

            if (finalAmount.compareTo(java.math.BigDecimal.ZERO) < 0) finalAmount = java.math.BigDecimal.ZERO;
            inv.setFinalAmount(finalAmount);
            invoiceRepository.save(inv);

            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Detail updated");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to update detail: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    public BaseRespone deleteDetail(String orderCode, String detailCode) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = invoiceDetailRepository.findByOrderDetailCode(detailCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order detail not found");
                resp.setData(null);
                return resp;
            }
            InvoiceDetailEntity det = opt.get();
            if (det.getOrderEntity() == null || det.getOrderEntity().getOrderCode() == null || !det.getOrderEntity().getOrderCode().equals(orderCode)) {
                resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
                resp.setMessage("Detail does not belong to order");
                resp.setData(null);
                return resp;
            }
            invoiceDetailRepository.delete(det);
            InvoiceEntity inv = det.getOrderEntity();

            var all = invoiceDetailRepository.findByOrderEntity_OrderCode(orderCode);
            java.math.BigDecimal sumTotals = java.math.BigDecimal.ZERO;
            java.math.BigDecimal sumDiscounts = java.math.BigDecimal.ZERO;
            if (all != null) {
                for (var it : all) {
                    sumTotals = sumTotals.add(it.getTotalAmount() == null ? java.math.BigDecimal.ZERO : it.getTotalAmount());
                    sumDiscounts = sumDiscounts.add(it.getDiscountValue() == null ? java.math.BigDecimal.ZERO : it.getDiscountValue());
                }
            }
            inv.setTotalAmount(sumTotals);
            java.math.BigDecimal orderLevelDiscount3 = inv.getDiscount() == null ? java.math.BigDecimal.ZERO : inv.getDiscount();
            inv.setFinalAmount(sumTotals.subtract(sumDiscounts).subtract(orderLevelDiscount3));
            invoiceRepository.save(inv);

            resp.setStatusCode(HttpStatus.OK.value());
            resp.setMessage("Detail deleted");
            resp.setData(null);
        } catch (Exception ex) {
            resp.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to delete detail: " + ex.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    // =================== SOFT DELETE ===================

    public BaseRespone softDelete(String orderCode) {
        BaseRespone resp = new BaseRespone();
        try {
            var opt = invoiceRepository.findByOrderCode(orderCode);
            if (opt.isEmpty()) {
                resp.setStatusCode(org.springframework.http.HttpStatus.NOT_FOUND.value());
                resp.setMessage("Order not found");
                resp.setData(null);
                return resp;
            }
            InvoiceEntity inv = opt.get();
            if (inv.getOrderStatus() != null && inv.getOrderStatus().equalsIgnoreCase("cancelled")) {
                resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
                resp.setMessage("Order already deleted");
                resp.setData(toResp(inv));
                return resp;
            }
            inv.setOrderStatus("cancelled");
            InvoiceEntity saved = invoiceRepository.save(inv);
            resp.setStatusCode(org.springframework.http.HttpStatus.OK.value());
            resp.setMessage("Order deleted");
            resp.setData(toResp(saved));
        } catch (Exception e) {
            resp.setStatusCode(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.value());
            resp.setMessage("Failed to delete order: " + e.getMessage());
            resp.setData(null);
        }
        return resp;
    }

    // =================== MAP ENTITY -> RESPONSE ===================

    private OrderRespone toResp(InvoiceEntity inv) {
        if (inv == null) return null;
        OrderRespone r = new OrderRespone();
        r.setOrderCode(inv.getOrderCode());
        r.setDiscount(inv.getDiscount());
        r.setTotalAmount(inv.getTotalAmount());
        r.setFinalAmount(inv.getFinalAmount());
        if (inv.getCustomerEntity() != null) r.setCustomerCode(inv.getCustomerEntity().getCustomerCode());
        if (inv.getEmployeeEntity() != null) r.setEmployeeCode(inv.getEmployeeEntity().getEmployeeCode());

        try {
            if (inv.getCustomerEntity() != null && inv.getCustomerEntity().getCustomerName() != null) {
                r.setCustomerName(inv.getCustomerEntity().getCustomerName());
            } else if (r.getCustomerCode() != null) {
                var custOpt = customerRepository.findByCustomerCode(r.getCustomerCode());
                if (custOpt.isPresent()) r.setCustomerName(custOpt.get().getCustomerName());
            }
        } catch (Exception ignore) {}

        try {
            if (inv.getCustomerEntity() != null && inv.getCustomerEntity().getAccountEntity() != null && inv.getCustomerEntity().getAccountEntity().getEmail() != null) {
                r.setCustomerEmail(inv.getCustomerEntity().getAccountEntity().getEmail());
            } else if (r.getCustomerCode() != null) {
                var custOpt2 = customerRepository.findByCustomerCode(r.getCustomerCode());
                if (custOpt2.isPresent() && custOpt2.get().getAccountEntity() != null) {
                    r.setCustomerEmail(custOpt2.get().getAccountEntity().getEmail());
                }
            }
        } catch (Exception ignore) {}

        try {
            if (inv.getEmployeeEntity() != null && inv.getEmployeeEntity().getEmployeeName() != null) {
                r.setEmployeeName(inv.getEmployeeEntity().getEmployeeName());
            } else if (r.getEmployeeCode() != null) {
                var empOpt = employeeRepository.findByEmployeeCode(r.getEmployeeCode());
                if (empOpt.isPresent()) r.setEmployeeName(empOpt.get().getEmployeeName());
            }
        } catch (Exception ignore) {}
        // `promotion_order` table removed — use promotion/coupon fields stored on the order
        r.setPromotionCustomerCode(inv.getPromotionCustomerCode());
        r.setPromotionCustomerValue(inv.getPromotionCustomerValue());
        r.setCouponCode(inv.getCouponCode());
        r.setCouponDiscountValue(inv.getCouponDiscountValue());
        r.setNote(inv.getNote());
        r.setAddress(inv.getAddress());
        r.setPhoneNumber(inv.getPhoneNumber());
        r.setIsPaid(inv.getIsPaid());
        r.setOrderStatus(inv.getOrderStatus());

        if (inv.getOrderType() != null) r.setOrderType(inv.getOrderType().name());
        if (inv.getPaymentMethod() != null) r.setPaymentMethod(inv.getPaymentMethod().name());

        try {
            var cd = inv.getCreatedDate();
            if (cd != null) r.setOrderDate(cd);
        } catch (Exception ignore) {}

        List<OrderDetailRespone> outDetails = new ArrayList<>();
        if (inv.getOrderDetailList() != null) {
            for (InvoiceDetailEntity d : inv.getOrderDetailList()) {
                OrderDetailRespone od = new OrderDetailRespone();
                od.setOrderDetailCode(d.getOrderDetailCode());
                if (d.getProductEntity() != null) {
                    od.setProductCode(d.getProductEntity().getProductCode());
                    try {
                        if (d.getProductEntity().getProductName() != null)
                            od.setProductName(d.getProductEntity().getProductName());
                        if (d.getProductEntity().getImage() != null)
                            od.setImage(d.getProductEntity().getImage());
                    } catch (Exception ignore) {}
                } else {
                    if (d.getProductEntity() != null)
                        od.setProductCode(d.getProductEntity().getProductCode());
                }
                od.setQuantity(d.getQuantity());
                od.setUnitPrice(d.getUnitPrice());
                od.setTotalAmount(d.getTotalAmount());
                od.setPromotionCode(d.getPromotionCode());
                od.setDiscountValue(d.getDiscountValue());
                od.setFinalPrice(d.getFinalPrice());

                try {
                    if ((od.getProductName() == null || od.getProductName().isBlank()) && od.getProductCode() != null) {
                        var pOpt = productRepository.findByProductCode(od.getProductCode());
                        if (pOpt.isPresent()) {
                            var p = pOpt.get();
                            if (p.getProductName() != null) od.setProductName(p.getProductName());
                            if (p.getImage() != null) od.setImage(p.getImage());
                        }
                    }
                } catch (Exception ignore) {}
                outDetails.add(od);
            }
        }
        r.setDetails(outDetails);
        return r;
    }

    // =================== HELPER: delivered-like ===================

    private boolean isDeliveredLike(String status) {
        if (status == null) return false;
        String s = status.toLowerCase();
        return s.equals("delivered") ||
               s.equals("received_goods") ||
               s.equals("received") ||
               s.equals("completed");
    }

    // =================== INVENTORY FIFO ===================

    private void updateQuantitySoldForProduct(String productCode, int quantityToSell) {
        try {
            var importDetails = purchaseOrderDetailRepository.findByProductEntity_ProductCodeAndImportInvoiceEntity_StatusOrderByCreatedDateAsc(productCode, "APPROVED");

            int remainingToSell = quantityToSell;

            for (var detail : importDetails) {
                if (remainingToSell <= 0) break;

                int quantityImported = detail.getQuantityImported() == null ? 0 : detail.getQuantityImported();
                int quantitySold = detail.getQuantitySold() == null ? 0 : detail.getQuantitySold();
                int available = quantityImported - quantitySold;

                if (available > 0) {
                    int toSellFromThisBatch = Math.min(remainingToSell, available);
                    detail.setQuantitySold(quantitySold + toSellFromThisBatch);

                    purchaseOrderDetailRepository.save(detail);
                    purchaseOrderService.updateInventoryDetailQuantities(detail);

                    remainingToSell -= toSellFromThisBatch;
                }
            }
        } catch (Exception ex) {
            
        }
    }
}
