package com.spring.io.qr.vision;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller để demo các chức năng của QrCodePlugin
 */
@Slf4j
@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrCodeController {

    private final QrCodePlugin qrCodePlugin;
    private final QrCodeRegionDetector regionDetector;

    /**
     * Tạo QR code từ text
     * @param text Nội dung cần encode
     * @param width Chiều rộng (default: 300)
     * @param height Chiều cao (default: 300)
     * @return QR code dưới dạng PNG
     */
    @GetMapping("/generate")
    public ResponseEntity<byte[]> generateQrCode(
            @RequestParam String text,
            @RequestParam(defaultValue = "300") int width,
            @RequestParam(defaultValue = "300") int height) {
        
        try {
            byte[] qrCodeBytes = qrCodePlugin.generateQrCodeBytes(text, width, height, "PNG");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "qrcode.png");
            
            return new ResponseEntity<>(qrCodeBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error generating QR code: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Upload ảnh và decode QR code/barcode
     * @param file File ảnh upload
     * @return JSON chứa kết quả decode
     */
    @PostMapping("/decode")
    public ResponseEntity<Map<String, List<String>>> decodeFromImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            // Kiểm tra file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().build();
            }
            
            // Convert MultipartFile to BufferedImage
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            if (image == null) {
                return ResponseEntity.badRequest().build();
            }
            
            // Decode tất cả các loại mã
            Map<String, List<String>> results = qrCodePlugin.detectAllCodes(image);
            
            if (results.isEmpty()) {
                log.warn("No codes detected in uploaded image");
                return ResponseEntity.ok(results); // Trả về map rỗng thay vì NOT_FOUND
            }
            
            return ResponseEntity.ok(results);
            
        } catch (IOException e) {
            log.error("Error processing uploaded image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Decode QR code với BoofCV
     * @param file File ảnh upload
     * @return JSON chứa kết quả decode QR code
     */
    @PostMapping("/decode/qr/boofcv")
    public ResponseEntity<List<String>> decodeQrCodeBoofCV(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            if (image == null) {
                return ResponseEntity.badRequest().build();
            }
            
            List<String> results = qrCodePlugin.detectAndDecodeQrCodeBoofCV(image);
            return ResponseEntity.ok(results);
            
        } catch (IOException e) {
            log.error("Error processing uploaded image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Decode QR code với ZXing
     * @param file File ảnh upload
     * @return JSON chứa kết quả decode QR code
     */
    @PostMapping("/decode/qr/zxing")
    public ResponseEntity<String> decodeQrCodeZXing(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            if (image == null) {
                return ResponseEntity.badRequest().build();
            }
            
            String result = qrCodePlugin.detectAndDecodeQrCodeZXing(image);
            if (result == null) {
                return ResponseEntity.ok(""); // Trả về string rỗng thay vì NOT_FOUND
            }
            
            return ResponseEntity.ok(result);
            
        } catch (IOException e) {
            log.error("Error processing uploaded image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Decode barcode
     * @param file File ảnh upload
     * @return JSON chứa kết quả decode barcode
     */
    @PostMapping("/decode/barcode")
    public ResponseEntity<String> decodeBarcode(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            if (image == null) {
                return ResponseEntity.badRequest().build();
            }
            
            String result = qrCodePlugin.detectAndDecodeBarcode(image);
            if (result == null) {
                return ResponseEntity.ok(""); // Trả về string rỗng thay vì NOT_FOUND
            }
            
            return ResponseEntity.ok(result);
            
        } catch (IOException e) {
            log.error("Error processing uploaded image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Tạo QR code với custom content-type
     * @param text Nội dung cần encode
     * @param width Chiều rộng
     * @param height Chiều cao
     * @param format Format ảnh (PNG, JPG)
     * @return QR code với format được chỉ định
     */
    @GetMapping("/generate/{format}")
    public ResponseEntity<byte[]> generateQrCodeWithFormat(
            @RequestParam String text,
            @RequestParam(defaultValue = "300") int width,
            @RequestParam(defaultValue = "300") int height,
            @PathVariable String format) {
        
        try {
            String upperFormat = format.toUpperCase();
            if (!upperFormat.equals("PNG") && !upperFormat.equals("JPG") && !upperFormat.equals("JPEG")) {
                return ResponseEntity.badRequest().build();
            }
            
            byte[] qrCodeBytes = qrCodePlugin.generateQrCodeBytes(text, width, height, upperFormat);
            
            HttpHeaders headers = new HttpHeaders();
            if (upperFormat.equals("PNG")) {
                headers.setContentType(MediaType.IMAGE_PNG);
            } else {
                headers.setContentType(MediaType.IMAGE_JPEG);
            }
            headers.setContentDispositionFormData("attachment", "qrcode." + format.toLowerCase());
            
            return new ResponseEntity<>(qrCodeBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error generating QR code: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Nhận diện QR code/barcode trong vùng bbox cụ thể
     * @param file Ảnh upload
     * @param x Tọa độ x góc trái trên của bbox
     * @param y Tọa độ y góc trái trên của bbox  
     * @param width Chiều rộng bbox
     * @param height Chiều cao bbox
     * @return Kết quả detection trong vùng bbox
     */
    @PostMapping("/decode/region")
    public ResponseEntity<Map<String, Object>> decodeInRegion(
            @RequestParam("file") MultipartFile file,
            @RequestParam int x,
            @RequestParam int y,
            @RequestParam int width,
            @RequestParam int height) {
        
        try {
            if (file.isEmpty()) {
                log.warn("Empty file uploaded for region decode");
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "No file uploaded"
                ));
            }

            // Đọc ảnh từ file upload
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            if (image == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Invalid image file"
                ));
            }

            // Tạo bbox
            QrCodeRegionDetector.BoundingBox bbox = new QrCodeRegionDetector.BoundingBox(x, y, width, height);
            
            // Kiểm tra bbox có hợp lệ không
            if (!bbox.isValidForImage(image.getWidth(), image.getHeight())) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Invalid bounding box for image size",
                    "image_size", image.getWidth() + "x" + image.getHeight(),
                    "bbox", bbox.toString()
                ));
            }

            // Detect codes trong region
            Map<String, List<String>> detectedCodes = regionDetector.detectAllCodesInRegion(image, bbox);

            if (detectedCodes.isEmpty()) {
                log.warn("No codes detected in region {}", bbox);
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "detected_codes", Map.of(),
                    "bbox", Map.of("x", x, "y", y, "width", width, "height", height),
                    "message", "No codes detected in specified region"
                ));
            }

            log.info("Successfully detected {} types of codes in region {}", detectedCodes.size(), bbox);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "detected_codes", detectedCodes,
                "bbox", Map.of("x", x, "y", y, "width", width, "height", height),
                "image_size", Map.of("width", image.getWidth(), "height", image.getHeight())
            ));

        } catch (IOException e) {
            log.error("Error reading image file for region decode: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "error", "Failed to read image file"
            ));
        } catch (Exception e) {
            log.error("Error processing region decode: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "error", "Internal server error: " + e.getMessage()
            ));
        }
    }

    /**
     * Extract integer value from simple JSON string
     */
    private int extractJsonInt(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*(\\d+)";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        throw new IllegalArgumentException("Key " + key + " not found in JSON");
    }
}
