package com.spring.io.qr.vision;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CLI interface cho QR Code Plugin
 * Cho phép chạy từ command line với các tham số
 */
@Slf4j
@Component
public class QrCodeCLI implements CommandLineRunner {

    @Autowired
    private QrCodePlugin qrCodePlugin;

    @Autowired
    private QrCodeRegionDetector regionDetector;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0].toLowerCase();
        
        try {
            switch (command) {
                case "generate":
                case "gen":
                    handleGenerate(args);
                    break;
                case "decode":
                case "dec":
                    handleDecode(args);
                    break;
                case "decode-region":
                case "region":
                    handleDecodeRegion(args);
                    break;
                case "help":
                case "-h":
                case "--help":
                    printUsage();
                    break;
                case "server":
                    // Không làm gì, để Spring Boot tự khởi động server
                    log.info("Starting QR Code server on http://localhost:8080");
                    break;
                default:
                    log.error("Unknown command: {}", command);
                    printUsage();
                    System.exit(1);
            }
        } catch (Exception e) {
            log.error("Error executing command: {}", e.getMessage());
            System.exit(1);
        }
        
        // Nếu không phải server mode thì thoát
        if (!"server".equals(command)) {
            System.exit(0);
        }
    }

    private void handleGenerate(String[] args) throws Exception {
        if (args.length < 3) {
            log.error("Usage: java -jar vision.jar generate <text> <output_file> [width] [height] [format]");
            System.exit(1);
        }

        String text = args[1];
        String outputFile = args[2];
        int width = args.length > 3 ? Integer.parseInt(args[3]) : 300;
        int height = args.length > 4 ? Integer.parseInt(args[4]) : 300;
        String format = args.length > 5 ? args[5].toUpperCase() : "PNG";

        log.info("Generating QR code for: {}", text);
        qrCodePlugin.saveQrCodeToFile(text, width, height, outputFile, format);
        
        // Output JSON result for Python
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "QR code generated successfully");
        result.put("output_file", outputFile);
        result.put("text", text);
        result.put("width", width);
        result.put("height", height);
        result.put("format", format);
        
        System.out.println(objectMapper.writeValueAsString(result));
    }

    private void handleDecode(String[] args) throws Exception {
        if (args.length < 2) {
            log.error("Usage: java -jar vision.jar decode <image_file> [mode]");
            System.exit(1);
        }

        String imageFile = args[1];
        String mode = args.length > 2 ? args[2].toLowerCase() : "all";

        if (!new File(imageFile).exists()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Image file not found: " + imageFile);
            System.out.println(objectMapper.writeValueAsString(result));
            return;
        }

        log.info("Decoding image: {}", imageFile);
        BufferedImage image = ImageIO.read(new File(imageFile));
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("image_file", imageFile);
        result.put("mode", mode);

        switch (mode) {
            case "qr":
            case "qr-zxing":
                String qrResult = qrCodePlugin.detectAndDecodeQrCodeZXing(image);
                result.put("qr_code", qrResult != null ? qrResult : "");
                break;
            case "qr-boofcv":
                List<String> boofCVResults = qrCodePlugin.detectAndDecodeQrCodeBoofCV(image);
                result.put("qr_codes", boofCVResults);
                break;
            case "barcode":
                String barcodeResult = qrCodePlugin.detectAndDecodeBarcode(image);
                result.put("barcode", barcodeResult != null ? barcodeResult : "");
                break;
            case "all":
            default:
                Map<String, List<String>> allResults = qrCodePlugin.detectAllCodes(image);
                result.put("detected_codes", allResults);
                break;
        }

        System.out.println(objectMapper.writeValueAsString(result));
    }

    private void printUsage() {
        System.out.println("QR Code & Barcode Tool");
        System.out.println("Usage:");
        System.out.println("  java -jar vision.jar <command> [options]");
        System.out.println();
        System.out.println("Commands:");
        System.out.println("  generate|gen <text> <output_file> [width] [height] [format]");
        System.out.println("    - Generate QR code from text");
        System.out.println("    - Example: java -jar vision.jar generate \"Hello World\" qr.png 300 300 PNG");
        System.out.println();
        System.out.println("  decode|dec <image_file> [mode]");
        System.out.println("    - Decode QR code/barcode from image");
        System.out.println("    - Modes: all, qr, qr-zxing, qr-boofcv, barcode");
        System.out.println("    - Example: java -jar vision.jar decode image.png all");
        System.out.println();
        System.out.println("  decode-region|region <image_file> <x> <y> <width> <height> [mode]");
        System.out.println("    - Decode QR code/barcode from specific region");
        System.out.println("    - Example: java -jar vision.jar region image.png 100 100 200 200 all");
        System.out.println();
        System.out.println("  server");
        System.out.println("    - Start web server on http://localhost:8080");
        System.out.println("    - Example: java -jar vision.jar server");
        System.out.println();
        System.out.println("  help|-h|--help");
        System.out.println("    - Show this help message");
    }

    private void handleDecodeRegion(String[] args) throws Exception {
        if (args.length < 6) {
            log.error("Usage: java -jar vision.jar decode-region <image_file> <x> <y> <width> <height> [mode]");
            System.exit(1);
        }

        String imageFile = args[1];
        int x = Integer.parseInt(args[2]);
        int y = Integer.parseInt(args[3]);
        int width = Integer.parseInt(args[4]);
        int height = Integer.parseInt(args[5]);
        String mode = args.length > 6 ? args[6].toLowerCase() : "all";

        log.info("Decoding region [{},{} {}x{}] from: {}", x, y, width, height, imageFile);

        try {
            // Đọc ảnh
            BufferedImage image = javax.imageio.ImageIO.read(new java.io.File(imageFile));
            if (image == null) {
                throw new IllegalArgumentException("Cannot read image from: " + imageFile);
            }

            // Tạo bbox
            QrCodeRegionDetector.BoundingBox bbox = new QrCodeRegionDetector.BoundingBox(x, y, width, height);
            
            // Kiểm tra bbox hợp lệ
            if (!bbox.isValidForImage(image.getWidth(), image.getHeight())) {
                bbox = bbox.clampToImage(image.getWidth(), image.getHeight());
                log.warn("Adjusted bbox to fit image: {}", bbox);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("image_file", imageFile);
            result.put("bbox", Map.of("x", bbox.getX(), "y", bbox.getY(), 
                                    "width", bbox.getWidth(), "height", bbox.getHeight()));
            result.put("mode", mode);
            result.put("image_size", Map.of("width", image.getWidth(), "height", image.getHeight()));

            Map<String, List<String>> detectedCodes = new HashMap<>();

            switch (mode) {
                case "all":
                    detectedCodes = regionDetector.detectAllCodesInRegion(image, bbox);
                    break;
                case "qr":
                case "qr-all":
                    List<String> qrBoofCV = regionDetector.detectQrCodeInRegionBoofCV(image, bbox);
                    String qrZXing = regionDetector.detectQrCodeInRegionZXing(image, bbox);
                    if (!qrBoofCV.isEmpty()) {
                        detectedCodes.put("QR_CODE_BOOFCV", qrBoofCV);
                    }
                    if (qrZXing != null) {
                        detectedCodes.put("QR_CODE_ZXING", List.of(qrZXing));
                    }
                    break;
                case "qr-boofcv":
                    List<String> boofCV = regionDetector.detectQrCodeInRegionBoofCV(image, bbox);
                    if (!boofCV.isEmpty()) {
                        detectedCodes.put("QR_CODE_BOOFCV", boofCV);
                    }
                    break;
                case "qr-zxing":
                    String zxing = regionDetector.detectQrCodeInRegionZXing(image, bbox);
                    if (zxing != null) {
                        detectedCodes.put("QR_CODE_ZXING", List.of(zxing));
                    }
                    break;
                case "barcode":
                    String barcode = regionDetector.detectBarcodeInRegion(image, bbox);
                    if (barcode != null) {
                        detectedCodes.put("BARCODE", List.of(barcode));
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unknown mode: " + mode);
            }

            result.put("detected_codes", detectedCodes);
            
            if (detectedCodes.isEmpty()) {
                result.put("message", "No codes detected in specified region");
                log.warn("No codes detected in region");
            } else {
                result.put("message", "Successfully detected codes in region");
                log.info("Detected {} types of codes in region", detectedCodes.size());
            }

            System.out.println(objectMapper.writeValueAsString(result));

        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage());
            errorResult.put("image_file", imageFile);
            errorResult.put("bbox", Map.of("x", x, "y", y, "width", width, "height", height));
            
            System.out.println(objectMapper.writeValueAsString(errorResult));
            throw e;
        }
    }
}
