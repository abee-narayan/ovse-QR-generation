package com.example;

import io.jsonwebtoken.Jwts;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;

import java.io.ByteArrayOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.security.Security;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public class QrGenerator {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    public static void main(String[] args) {
        try {
            // 1. Load the RSA private key from PEM file
            String keyPath = "../rsaprivkey.pem";
            if (!Files.exists(Paths.get(keyPath))) {
                keyPath = "rsaprivkey.pem";
            }
            if (!Files.exists(Paths.get(keyPath))) {
                keyPath = "../../rsaprivkey.pem";
            }
            if (!Files.exists(Paths.get(keyPath))) {
                System.out.println("❌ Error: rsaprivkey.pem not found. Please ensure the key file is present.");
                return;
            }
            
            PrivateKey privateKey = loadPrivateKey(keyPath);

            // 2. Set timestamps
            long iat = System.currentTimeMillis() / 1000;
            long exp = iat + 300; // Valid for 5 minutes

            // 3. JWT Payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("txn", "94f63917-708a-4e58-12");
            payload.put("i", "credential");
            payload.put("lang", "23");
            payload.put("sc", "00001100000100000000000000000000001010101");
            payload.put("pop", 1);
            payload.put("ch", "qr");
            payload.put("m", "1");
            payload.put("ac", "000");
            payload.put("sa", "00b1");
            payload.put("cb", "http://localhost:3000/dev/local/api/v1/aadhar/callback");
            payload.put("aud", "https://myaadhaarstage.uidai.gov.in");
            payload.put("iss", "https://myaadhaarstage.uidai.gov.in/v1/esignet");
            payload.put("ht", "Name of the person");
            payload.put("aid", "");
            payload.put("asig", "");
            payload.put("jti", "8a9d7c2b-b932-4131-9e36-43f22a019be5");

            // 4. Create JWT
            String jwtToken = Jwts.builder()
                    .claims(payload)
                    .issuedAt(new java.util.Date(iat * 1000))
                    .expiration(new java.util.Date(exp * 1000))
                    .signWith(privateKey, Jwts.SIG.RS256)
                    .header().add("typ", "JWT").and()
                    .compact();

            System.out.println("🔐 JWT Token:");
            System.out.println(jwtToken);

            // 5. Encoding and QR steps
            String qrCodeValue = generateQrCodeValueFromJwt(jwtToken);
            System.out.println("🔢 QR Code Base10 Value:");
            System.out.println(qrCodeValue);
            System.out.println("Length: " + qrCodeValue.length());

            // 6. Generate QR code
            String qrUrl = "https://maadhaar.com/getIntent?value=" + qrCodeValue;
            generateQrCode(qrUrl, "qrcodessss.png");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static PrivateKey loadPrivateKey(String filename) throws Exception {
        try (PEMParser pemParser = new PEMParser(new FileReader(filename))) {
            Object object = pemParser.readObject();
            JcaPEMKeyConverter converter = new JcaPEMKeyConverter().setProvider("BC");
            
            if (object instanceof PEMKeyPair) {
                return converter.getPrivateKey(((PEMKeyPair) object).getPrivateKeyInfo());
            } else if (object instanceof org.bouncycastle.asn1.pkcs.PrivateKeyInfo) {
                return converter.getPrivateKey((org.bouncycastle.asn1.pkcs.PrivateKeyInfo) object);
            } else {
                throw new IllegalArgumentException("Unknown key format in PEM file");
            }
        }
    }

    private static String generateQrCodeValueFromJwt(String jwtString) throws IOException {
        // Encode to ISO-8859-1 bytes
        byte[] byteArray = jwtString.getBytes(StandardCharsets.ISO_8859_1);
        
        // Append delimiter (255)
        byte[] byteArrayWithDelimiter = new byte[byteArray.length + 1];
        System.arraycopy(byteArray, 0, byteArrayWithDelimiter, 0, byteArray.length);
        byteArrayWithDelimiter[byteArray.length] = (byte) 255;
        
        // Compress data using GZIP
        byte[] compressedData = compressData(byteArrayWithDelimiter);
        
        // Convert byte array to BigInt
        // In Java, BigInteger(1, bytes) treats the byte array as positive magnitude (big-endian)
        BigInteger bigInt = new BigInteger(1, compressedData);
        
        // Convert BigInt to Base10 string
        return bigInt.toString(10);
    }

    private static byte[] compressData(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOS = new GZIPOutputStream(baos)) {
            gzipOS.write(data);
        }
        return baos.toByteArray();
    }

    private static void generateQrCode(String data, String fileName) {
        System.out.println("🧾 Generating QR code...");
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 4);

            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 500, 500, hints);

            Path path = Paths.get(fileName);
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            System.out.println("✅ QR code saved as " + fileName);
        } catch (Exception e) {
            System.out.println("❌ Error saving QR code image:");
            e.printStackTrace();
        }
    }
}
