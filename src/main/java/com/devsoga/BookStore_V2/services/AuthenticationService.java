package com.devsoga.BookStore_V2.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.devsoga.BookStore_V2.dtos.requests.LoginRequest;
import com.devsoga.BookStore_V2.dtos.responses.AccountRespone;
import com.devsoga.BookStore_V2.enties.AccountEntity;
import com.devsoga.BookStore_V2.enties.PromotionEntity;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.repositories.PromotionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PromotionRepository promotionRepository;
    private final AccountService accountService;

    public BaseRespone login(LoginRequest request) {
         UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());

        // Gọi Spring Security để xác thực
        Authentication authentication = authenticationManager.authenticate(authToken);
        
        AccountEntity account = (AccountEntity) authentication.getPrincipal();

        // Reject login when account status is explicitly false (disabled)
        if (account.getStatus() != null && Boolean.FALSE.equals(account.getStatus())) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(403);
            resp.setMessage("Account is disabled");
            resp.setData(null);
            return resp;
        }

        String accessToken = jwtService.generateAccessToken(account);
        String refreshToken = jwtService.generateRefreshToken(account);

        // Use AccountService.mapToDto() which includes phoneNumber and address mapping
        AccountRespone dto = accountService.mapToDto(account);
        
        // Set login-specific tokens
        dto.setAccessToken(accessToken);
        dto.setRefreshToken(refreshToken);

        // wrap into BaseRespone
        BaseRespone response = new BaseRespone();
        response.setStatusCode(200);
        response.setMessage("Login successful");
        response.setData(dto);
        return response;
    }
}
