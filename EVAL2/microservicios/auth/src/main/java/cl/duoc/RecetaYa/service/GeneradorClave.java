package cl.duoc.RecetaYa.service;

import javax.crypto.SecretKey;
import io.jsonwebtoken.Jwts;
import java.util.Base64;

public class GeneradorClave {
    public static void main(String[] args){
        SecretKey secretKey = Jwts.SIG.HS256.key().build();

        String claveBase64 = Base64.getEncoder()
                .encodeToString(secretKey.getEncoded());

        System.out.println(claveBase64);
    }

}
