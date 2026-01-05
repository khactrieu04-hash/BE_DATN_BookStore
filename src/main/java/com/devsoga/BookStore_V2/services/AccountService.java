package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.PasswordResetRequest;
import com.devsoga.BookStore_V2.dtos.requests.RegisterRequest;
import com.devsoga.BookStore_V2.dtos.responses.AccountRespone;
import com.devsoga.BookStore_V2.enties.AccountEntity;
import com.devsoga.BookStore_V2.enties.Email;
import com.devsoga.BookStore_V2.enties.RoleEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.AccountRepository;
import com.devsoga.BookStore_V2.repositories.PromotionRepository;
import com.devsoga.BookStore_V2.repositories.RoleRepository;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.devsoga.BookStore_V2.dtos.requests.CustomerAccountUpdateRequest;

@Service
public class AccountService {
	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private PromotionRepository promotionRepository;
    
    @Autowired
    private com.devsoga.BookStore_V2.repositories.CustomerRepository customerRepository;

	@Autowired
	private com.devsoga.BookStore_V2.repositories.EmployeeRepository employeeRepository;

	// ================== HELPER MAP ENTITY -> DTO ==================
	public AccountRespone mapToDto(AccountEntity acct) {
		AccountRespone dto = new AccountRespone();
		dto.setAccountCode(acct.getAccountCode());
		dto.setUsername(acct.getUsername());
		dto.setEmail(acct.getEmail());

		String roleCode = acct.getRoleEntity() != null ? acct.getRoleEntity().getRoleCode() : null;
		dto.setRoleCode(roleCode);

		// only return customer info when role is USER
		if ("USER".equalsIgnoreCase(roleCode)) {
			String customerCode = null;
			com.devsoga.BookStore_V2.enties.CustomerEntity customer = null;
			if (acct.getCustomerList() != null && !acct.getCustomerList().isEmpty()) {
				customer = acct.getCustomerList().get(0);
			} else if (acct.getAccountCode() != null) {
				var list = customerRepository.findByAccountEntity_AccountCode(acct.getAccountCode());
				if (list != null && !list.isEmpty()) customer = list.get(0);
			}
			if (customer != null) {
				customerCode = customer.getCustomerCode();
				dto.setCustomerName(customer.getCustomerName());
				// include customer address
				dto.setAddress(customer.getAddress());
				try {
					if (customer.getPoints() != null) dto.setPoints(java.math.BigDecimal.valueOf(customer.getPoints()));
				} catch (Exception ex) {
					// ignore
				}
				if (customer.getCustomerTypeEntity() != null) {
					var ct = customer.getCustomerTypeEntity();
					dto.setCustomerTypeCode(ct.getCustomerTypeCode());
					dto.setCustomerTypeName(ct.getCustomerTypeName());
					if (ct.getPromotionCode() != null && !ct.getPromotionCode().isBlank()) {
						dto.setPromotion_code(ct.getPromotionCode());
						try {
							var promo = promotionRepository.findByPromotionCode(ct.getPromotionCode()).orElse(null);
							if (promo != null && promo.getValue() != null) {
								dto.setMemberDiscount(promo.getValue());
							}
						} catch (Exception ex) {
							// ignore and leave memberDiscount null
						}
					}
				}
			}
			dto.setCustomerCode(customerCode);
			// always include account phone number when available
			dto.setPhoneNumber(acct.getPhoneNumber());
		} else {
			dto.setCustomerCode(null);
			// nếu có employeeList thì map thêm
			if (acct.getEmployeeList() != null && !acct.getEmployeeList().isEmpty()) {
				var emp = acct.getEmployeeList().get(0);
				dto.setEmployeeCode(emp.getEmployeeCode());
				dto.setEmployeeName(emp.getEmployeeName());
			}
		}

		// accessToken / refreshToken để null (login sẽ set)
		dto.setAccessToken(null);
		dto.setRefreshToken(null);

		return dto;
	}
  
	// ================== LẤY 1 ACCOUNT THEO USERNAME ==================
	public BaseRespone getAccountDetails(String username) {
		BaseRespone response = new BaseRespone();
		List<AccountEntity> listAccount = accountRepository.findByUsername(username);

		if (!listAccount.isEmpty()) {
			AccountEntity acct = listAccount.get(0);
			AccountRespone dto = mapToDto(acct);

			response.setStatusCode(200);
			response.setMessage("Account found");
			response.setData(dto);
		} else {
			throw new RuntimeException("Account not found");
		}
		return response;
	}

	// ================== LẤY 1 ACCOUNT THEO PHONE ==================
	public BaseRespone getAccountDetailsByPhone(String phoneNumber) {
		BaseRespone response = new BaseRespone();
		List<AccountEntity> listAccount = accountRepository.findByPhoneNumber(phoneNumber);

		if (!listAccount.isEmpty()) {
			AccountEntity acct = listAccount.get(0);
			AccountRespone dto = mapToDto(acct);

			response.setStatusCode(200);
			response.setMessage("Account found by phone");
			response.setData(dto);
		} else {
			response.setStatusCode(404);
			response.setMessage("Account not found for phone: " + phoneNumber);
			response.setData(null);
		}
		return response;
	}


	public BaseRespone getAllAccounts() {
		BaseRespone response = new BaseRespone();

		List<AccountRespone> dtoList = accountRepository.findAll().stream().map(this::mapToDto)
				.collect(Collectors.toList());

		response.setStatusCode(200);
		response.setMessage("Account list");
		response.setData(dtoList);
		return response;
	}

	// ================== TẠO ACCOUNT ==================
	public BaseRespone createAccount(RegisterRequest request) {
		// check for duplicate username
		List<AccountEntity> existing = accountRepository.findByUsername(request.getUsername());
		if (existing != null && !existing.isEmpty()) {
			throw new RuntimeException("Account already exists");
		}
		// create and save the account
		AccountEntity accountEntity = new AccountEntity();
		accountEntity.setUsername(request.getUsername());
		String rawPassword = request.getPassword();
		if (rawPassword != null && !rawPassword.isBlank()) {
			accountEntity.setPassword(passwordEncoder.encode(rawPassword));
		} else {
			accountEntity.setPassword(null);
		}
		accountEntity.setEmail(request.getEmail());

		// generate account code if not provided
		String acctCode = request.getAccountCode();
		if (acctCode == null || acctCode.isBlank()) {
			long epoch = System.currentTimeMillis() / 1000L;
			int rnd = (int) (Math.random() * 900) + 100;
			acctCode = "AC_" + epoch + rnd;
		}
		accountEntity.setAccountCode(acctCode);

		// determine role: default to USER when not provided
		String roleCode = request.getRoleCode();
		if (roleCode == null || roleCode.isBlank()) {
			roleCode = "USER";
		}
		RoleEntity role = roleRepository.findByRoleCode(roleCode).orElse(null);
		accountEntity.setRoleEntity(role);
		AccountEntity saved = accountRepository.save(accountEntity);

		// create related customer or employee depending on role
		if ("USER".equalsIgnoreCase(roleCode)) {
			// create customer
			com.devsoga.BookStore_V2.enties.CustomerEntity cust = new com.devsoga.BookStore_V2.enties.CustomerEntity();
			// generate customer code
			long epoch = System.currentTimeMillis() / 1000L;
			int rnd = (int) (Math.random() * 900) + 100;
			String custCode = "CUS_" + epoch + rnd;
			cust.setCustomerCode(custCode);
			cust.setCustomerName(request.getUsername());
			cust.setAccountEntity(saved);
			customerRepository.save(cust);
		} else {
			// create employee for other roles
			com.devsoga.BookStore_V2.enties.EmployeeEntity emp = new com.devsoga.BookStore_V2.enties.EmployeeEntity();
			long epoch2 = System.currentTimeMillis() / 1000L;
			int rnd2 = (int) (Math.random() * 900) + 100;
			String empCode = "EMP_" + epoch2 + rnd2;
			emp.setEmployeeCode(empCode);
			emp.setEmployeeName(request.getUsername());
			emp.setAccountEntity(saved);
			employeeRepository.save(emp);
		}

		BaseRespone resp = getAccountDetails(saved.getUsername());
		// override message and status for creation
		resp.setStatusCode(201);
		resp.setMessage("Account created successfully");
		return resp;
	}

	// ================== PASSWORD RESET ==================
	@Autowired
	private EmailService emailService;

	private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
	private static final SecureRandom RANDOM = new SecureRandom();

	public BaseRespone resetCustomerPassword(PasswordResetRequest request) {
		BaseRespone response = new BaseRespone();
		
		try {
			// Find account by email or phone
			Optional<AccountEntity> accountOpt = Optional.empty();
			
			if (StringUtils.hasText(request.getEmail())) {
				accountOpt = accountRepository.findByEmail(request.getEmail());
			} else if (StringUtils.hasText(request.getPhoneNumber())) {
				accountOpt = accountRepository.findFirstByPhoneNumber(request.getPhoneNumber());
			}
			
			if (accountOpt.isEmpty()) {
				response.setStatusCode(404);
				response.setMessage("Account not found with provided email/phone");
				response.setData(null);
				return response;
			}
			
			AccountEntity account = accountOpt.get();
			
			// Only allow reset for customer accounts (USER role)
			if (account.getRoleEntity() == null || !"USER".equalsIgnoreCase(account.getRoleEntity().getRoleCode())) {
				response.setStatusCode(403);
				response.setMessage("Password reset is only allowed for customer accounts");
				response.setData(null);
				return response;
			}
			
			// Generate new temporary password
			String newPassword = generateRandomPassword(8);
			String encodedPassword = passwordEncoder.encode(newPassword);
			
			// Update account password
			account.setPassword(encodedPassword);
			accountRepository.save(account);
			
			// Send email with new password
			Email emailToSend = new Email();
			emailToSend.setToEmail(account.getEmail());
			emailToSend.setSubject("Password Reset - BookStore");
			emailToSend.setBody(createPasswordResetEmailBody(account.getUsername(), newPassword));
			
			emailService.sendEmail(emailToSend);
			
			response.setStatusCode(200);
			response.setMessage("Password has been reset successfully. New password sent to your email.");
			response.setData("Email sent to: " + account.getEmail());
			return response;
			
		} catch (Exception e) {
			response.setStatusCode(500);
			response.setMessage("Failed to reset password: " + e.getMessage());
			response.setData(null);
			return response;
		}
	}

	// ================== UPDATE CUSTOMER PROFILE ==================
	public BaseRespone updateCustomerAccount(String username, CustomerAccountUpdateRequest req) {
		BaseRespone resp = new BaseRespone();
		List<AccountEntity> list = accountRepository.findByUsername(username);
		if (list == null || list.isEmpty()) {
			resp.setStatusCode(404);
			resp.setMessage("Account not found: " + username);
			resp.setData(null);
			return resp;
		}
		AccountEntity acct = list.get(0);
		// Allow status updates for any account. For other profile updates,
		// require the account to be a customer (role = USER).
		boolean hasNonStatusChange = false;
		if (StringUtils.hasText(req.getUsername())) hasNonStatusChange = true;
		if (StringUtils.hasText(req.getEmail())) hasNonStatusChange = true;
		if (StringUtils.hasText(req.getPassword())) hasNonStatusChange = true;
		if (StringUtils.hasText(req.getPhoneNumber())) hasNonStatusChange = true;
		if (StringUtils.hasText(req.getCustomerName())) hasNonStatusChange = true;
		if (req.getAddress() != null) hasNonStatusChange = true;

		if (hasNonStatusChange) {
			if (acct.getRoleEntity() == null || !"USER".equalsIgnoreCase(acct.getRoleEntity().getRoleCode())) {
				resp.setStatusCode(403);
				resp.setMessage("Only customer accounts can update profile fields via this endpoint");
				resp.setData(null);
				return resp;
			}
		}
		// validate and update username
		if (StringUtils.hasText(req.getUsername()) && !req.getUsername().equals(acct.getUsername())) {
			List<AccountEntity> ex = accountRepository.findByUsername(req.getUsername());
			if (ex != null && !ex.isEmpty()) {
				resp.setStatusCode(400);
				resp.setMessage("Username already in use");
				resp.setData(null);
				return resp;
			}
			acct.setUsername(req.getUsername());
		}

		// update email if provided and not conflicted
		if (StringUtils.hasText(req.getEmail()) && !req.getEmail().equals(acct.getEmail())) {
			Optional<AccountEntity> byEmail = accountRepository.findByEmail(req.getEmail());
			if (byEmail.isPresent()) {
				resp.setStatusCode(400);
				resp.setMessage("Email already in use");
				resp.setData(null);
				return resp;
			}
			acct.setEmail(req.getEmail());
		}

		// update phone if provided and not conflicted
		if (StringUtils.hasText(req.getPhoneNumber()) && !req.getPhoneNumber().equals(acct.getPhoneNumber())) {
			List<AccountEntity> byPhone = accountRepository.findByPhoneNumber(req.getPhoneNumber());
			if (byPhone != null && !byPhone.isEmpty()) {
				resp.setStatusCode(400);
				resp.setMessage("Phone number already in use");
				resp.setData(null);
				return resp;
			}
			acct.setPhoneNumber(req.getPhoneNumber());
		}

		// update password
		if (StringUtils.hasText(req.getPassword())) {
			acct.setPassword(passwordEncoder.encode(req.getPassword()));
		}

		// update status if provided
		if (req.getStatus() != null) {
			acct.setStatus(req.getStatus());
		}

		AccountEntity saved = accountRepository.save(acct);

		// update customer name
		if (StringUtils.hasText(req.getCustomerName())) {
			var custList = customerRepository.findByAccountEntity_AccountCode(saved.getAccountCode());
			if (custList != null && !custList.isEmpty()) {
				var cust = custList.get(0);
				cust.setCustomerName(req.getCustomerName());
				// update address if present
				if (req.getAddress() != null) cust.setAddress(req.getAddress());
				customerRepository.save(cust);
			} else {
				// create a customer record if none exists
				com.devsoga.BookStore_V2.enties.CustomerEntity cust = new com.devsoga.BookStore_V2.enties.CustomerEntity();
				cust.setCustomerCode("CUS_" + System.currentTimeMillis()%100000);
				cust.setCustomerName(req.getCustomerName());
				if (req.getAddress() != null) cust.setAddress(req.getAddress());
				cust.setAccountEntity(saved);
				customerRepository.save(cust);
			}
		}

		// return updated account DTO
		AccountRespone dto = mapToDto(saved);
		resp.setStatusCode(200);
		resp.setMessage("Account updated");
		resp.setData(dto);
		return resp;
	}
	
	private String generateRandomPassword(int length) {
		StringBuilder password = new StringBuilder();
		for (int i = 0; i < length; i++) {
			password.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
		}
		return password.toString();
	}
	
	private String createPasswordResetEmailBody(String username, String newPassword) {
		return String.format("""
			<html>
			<body>
				<h2>Password Reset - BookStore</h2>
				<p>Hello <strong>%s</strong>,</p>
				<p>Your password has been successfully reset. Here are your new login credentials:</p>
				<div style="background-color: #f5f5f5; padding: 15px; border-radius: 5px; margin: 20px 0;">
					<p><strong>Username:</strong> %s</p>
					<p><strong>New Password:</strong> <span style="color: #d32f2f; font-weight: bold;">%s</span></p>
				</div>
				<p><strong>Important:</strong> Please change this password after logging in for security purposes.</p>
				<p>If you did not request this password reset, please contact our support team immediately.</p>
				<br>
				<p>Best regards,<br>BookStore Team</p>
			</body>
			</html>
			""", username, username, newPassword);
	}
}
