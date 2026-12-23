package mk.ukim.finki.fooddeliverybackend.constants;

public class JwtConstants {
    public static final String SECRET_KEY = signingKey();

    private static String signingKey() {
        String configured = System.getenv("FD_JWT_SECRET");
        if (configured != null && !configured.isBlank()) return configured;
        byte[] key = new byte[32];
        new java.security.SecureRandom().nextBytes(key);
        return java.util.Base64.getEncoder().encodeToString(key);
    }
    public static final Long EXPIRATION_TIME = 864000000L;
    public static final String HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
}
