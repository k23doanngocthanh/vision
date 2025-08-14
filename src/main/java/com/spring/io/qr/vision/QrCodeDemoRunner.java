package com.spring.io.qr.vision;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Demo runner để test QR Code Plugin khi ứng dụng khởi động
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QrCodeDemoRunner implements CommandLineRunner {

    private final QrCodeService qrCodeService;

    @Override
    public void run(String... args) throws Exception {
        log.info("=== QR Code Plugin Demo Started ===");
        
        // Demo tạo QR code đơn giản
        qrCodeService.demoCreateQrCode();
        
        // Demo tạo nhiều loại QR code
        qrCodeService.demoCreateVariousQrCodes();
        
        log.info("=== QR Code Plugin Demo Completed ===");
        log.info("Web interface available at: http://localhost:8080");
        log.info("API endpoints:");
        log.info("  - GET  /api/qr/generate?text=<text>&width=300&height=300");
        log.info("  - POST /api/qr/decode (multipart file)");
        log.info("  - POST /api/qr/decode/qr/boofcv (multipart file)");
        log.info("  - POST /api/qr/decode/qr/zxing (multipart file)");
        log.info("  - POST /api/qr/decode/barcode (multipart file)");
    }
}
