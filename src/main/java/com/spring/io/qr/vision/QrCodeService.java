package com.spring.io.qr.vision;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Service demo sử dụng QrCodePlugin
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QrCodeService {

    private final QrCodePlugin qrCodePlugin;

    /**
     * Demo tạo QR code và lưu vào file
     */
    public void demoCreateQrCode() {
        try {
            String text = "https://github.com/spring-projects/spring-boot";
            String outputPath = "qrcode_demo.png";
            
            log.info("Creating QR code for: {}", text);
            qrCodePlugin.saveQrCodeToFile(text, 400, 400, outputPath, "PNG");
            log.info("QR code saved to: {}", outputPath);
            
        } catch (Exception e) {
            log.error("Error in demo create QR code: {}", e.getMessage());
        }
    }

    /**
     * Demo decode QR code từ file
     */
    public void demoDecodeQrCode(String imagePath) {
        try {
            log.info("Processing image: {}", imagePath);
            Map<String, List<String>> results = qrCodePlugin.processImageFile(imagePath);
            
            if (results.isEmpty()) {
                log.warn("No codes detected in image: {}", imagePath);
            } else {
                log.info("Detected codes:");
                results.forEach((type, codes) -> {
                    log.info("Type: {}", type);
                    codes.forEach(code -> log.info("  - {}", code));
                });
            }
            
        } catch (Exception e) {
            log.error("Error in demo decode: {}", e.getMessage());
        }
    }

    /**
     * Demo tạo QR code từ BufferedImage
     */
    public BufferedImage createQrCodeImage(String text, int size) {
        return qrCodePlugin.generateQrCode(text, size, size);
    }

    /**
     * Demo decode với từng method riêng biệt
     */
    public void demoDecodeWithSeparateMethods(String imagePath) {
        try {
            BufferedImage image = ImageIO.read(new File(imagePath));
            
            // Test BoofCV
            log.info("Testing BoofCV QR detection:");
            List<String> boofCVResults = qrCodePlugin.detectAndDecodeQrCodeBoofCV(image);
            boofCVResults.forEach(result -> log.info("BoofCV result: {}", result));
            
            // Test ZXing QR
            log.info("Testing ZXing QR detection:");
            String zxingQrResult = qrCodePlugin.detectAndDecodeQrCodeZXing(image);
            if (zxingQrResult != null) {
                log.info("ZXing QR result: {}", zxingQrResult);
            }
            
            // Test ZXing Barcode
            log.info("Testing ZXing Barcode detection:");
            String barcodeResult = qrCodePlugin.detectAndDecodeBarcode(image);
            if (barcodeResult != null) {
                log.info("Barcode result: {}", barcodeResult);
            }
            
        } catch (IOException e) {
            log.error("Error reading image: {}", e.getMessage());
        }
    }

    /**
     * Tạo QR code cho nhiều loại dữ liệu
     */
    public void demoCreateVariousQrCodes() {
        try {
            // URL
            qrCodePlugin.saveQrCodeToFile("https://www.google.com", 300, 300, "qr_url.png", "PNG");
            
            // Email
            qrCodePlugin.saveQrCodeToFile("mailto:test@example.com?subject=Hello&body=This is a test email", 
                    300, 300, "qr_email.png", "PNG");
            
            // Phone
            qrCodePlugin.saveQrCodeToFile("tel:+84123456789", 300, 300, "qr_phone.png", "PNG");
            
            // SMS
            qrCodePlugin.saveQrCodeToFile("sms:+84123456789?body=Hello from QR code", 
                    300, 300, "qr_sms.png", "PNG");
            
            // WiFi
            qrCodePlugin.saveQrCodeToFile("WIFI:T:WPA;S:MyNetwork;P:MyPassword;;", 
                    300, 300, "qr_wifi.png", "PNG");
            
            // Plain text
            qrCodePlugin.saveQrCodeToFile("Xin chào! Đây là QR code tiếng Việt có dấu.", 
                    300, 300, "qr_vietnamese.png", "PNG");
            
            log.info("Various QR codes created successfully!");
            
        } catch (Exception e) {
            log.error("Error creating various QR codes: {}", e.getMessage());
        }
    }
}
