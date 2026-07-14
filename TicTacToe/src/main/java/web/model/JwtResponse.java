package web.model;

public class JwtResponse {
    private String type;
    private String accessToken;
    private String refreshToken;

    public JwtResponse() {
    }

    public JwtResponse(String type, String accessToken, String refreshToken) {
        this.type = type;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    public String getType() {
        return type;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}