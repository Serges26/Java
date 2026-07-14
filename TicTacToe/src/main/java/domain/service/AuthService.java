package domain.service;

import domain.model.JwtAuthentication;
import web.model.JwtRequest;
import web.model.JwtResponse;
import web.model.RefreshJwtRequest;

public interface AuthService {
    JwtResponse login(JwtRequest request);
    JwtResponse getAccessToken(RefreshJwtRequest request);
    JwtResponse getRefreshToken(RefreshJwtRequest request);
    JwtAuthentication getAuthentication();
}