package com.spring.io.qr.vision;

import boofcv.abst.fiducial.QrCodeDetector;
import boofcv.factory.fiducial.ConfigQrCode;
import boofcv.factory.fiducial.FactoryFiducial;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.GrayU8;
import boofcv.alg.fiducial.qrcode.QrCode;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class nhận diện QR Code và Barcode trong vùng bbox cụ thể
 * Cho phép quét chỉ một phần của ảnh thay vì toàn bộ ảnh
 */
@Slf4j
@Component
public class QrCodeRegionDetector {

    /**
     * Class đại diện cho vùng bbox (bounding box)
     */
    public static class BoundingBox {
        private final int x;      // Tọa độ x góc trái trên
        private final int y;      // Tọa độ y góc trái trên  
        private final int width;  // Chiều rộng
        private final int height; // Chiều cao

        public BoundingBox(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }

        /**
         * Kiểm tra bbox có hợp lệ với kích thước ảnh không
         */
        public boolean isValidForImage(int imageWidth, int imageHeight) {
            return x >= 0 && y >= 0 && 
                   x + width <= imageWidth && 
                   y + height <= imageHeight &&
                   width > 0 && height > 0;
        }

        /**
         * Điều chỉnh bbox để phù hợp với kích thước ảnh
         */
        public BoundingBox clampToImage(int imageWidth, int imageHeight) {
            int clampedX = Math.max(0, Math.min(x, imageWidth - 1));
            int clampedY = Math.max(0, Math.min(y, imageHeight - 1));
            int clampedWidth = Math.min(width, imageWidth - clampedX);
            int clampedHeight = Math.min(height, imageHeight - clampedY);
            
            return new BoundingBox(clampedX, clampedY, clampedWidth, clampedHeight);
        }

        @Override
        public String toString() {
            return String.format("BBox[x=%d, y=%d, w=%d, h=%d]", x, y, width, height);
        }
    }

    /**
     * Cắt ảnh theo vùng bbox
     * @param sourceImage Ảnh gốc
     * @param bbox Vùng cần cắt
     * @return Ảnh đã được cắt theo bbox
     */
    public BufferedImage cropImageToBBox(BufferedImage sourceImage, BoundingBox bbox) {
        try {
            // Kiểm tra và điều chỉnh bbox nếu cần
            BoundingBox validBbox = bbox.clampToImage(sourceImage.getWidth(), sourceImage.getHeight());
            
            if (validBbox.getWidth() <= 0 || validBbox.getHeight() <= 0) {
                throw new IllegalArgumentException("Invalid bounding box after clamping: " + validBbox);
            }

            log.debug("Cropping image from {} to bbox: {}", 
                     sourceImage.getWidth() + "x" + sourceImage.getHeight(), 
                     validBbox);

            // Cắt ảnh theo bbox
            BufferedImage croppedImage = sourceImage.getSubimage(
                validBbox.getX(), 
                validBbox.getY(), 
                validBbox.getWidth(), 
                validBbox.getHeight()
            );

            // Tạo copy để tránh vấn đề với subimage
            BufferedImage result = new BufferedImage(
                croppedImage.getWidth(), 
                croppedImage.getHeight(), 
                croppedImage.getType()
            );
            
            Graphics2D g2d = result.createGraphics();
            g2d.drawImage(croppedImage, 0, 0, null);
            g2d.dispose();

            log.info("Successfully cropped image to bbox: {}", validBbox);
            return result;
            
        } catch (Exception e) {
            log.error("Error cropping image to bbox {}: {}", bbox, e.getMessage());
            throw new RuntimeException("Failed to crop image", e);
        }
    }

    /**
     * Nhận diện QR code trong vùng bbox sử dụng BoofCV
     * @param sourceImage Ảnh gốc
     * @param bbox Vùng bbox cần quét
     * @return List các QR code được tìm thấy trong vùng bbox
     */
    public List<String> detectQrCodeInRegionBoofCV(BufferedImage sourceImage, BoundingBox bbox) {
        List<String> results = new ArrayList<>();
        
        try {
            // Cắt ảnh theo bbox
            BufferedImage croppedImage = cropImageToBBox(sourceImage, bbox);
            
            // Sử dụng BoofCV để detect QR code
            ConfigQrCode config = new ConfigQrCode();
            GrayU8 gray = ConvertBufferedImage.convertFrom(croppedImage, (GrayU8) null);
            QrCodeDetector<GrayU8> detector = FactoryFiducial.qrcode(config, GrayU8.class);
            detector.process(gray);

            List<QrCode> detections = detector.getDetections();
            
            for (QrCode detection : detections) {
                String message = detection.message;
                results.add(message);
                log.info("QR Code detected in bbox {} (BoofCV): {}", bbox, message);
            }
            
            if (results.isEmpty()) {
                log.debug("No QR codes detected in bbox {} using BoofCV", bbox);
            }
            
        } catch (Exception e) {
            log.error("Error detecting QR code in bbox {} with BoofCV: {}", bbox, e.getMessage());
        }
        
        return results;
    }

    /**
     * Nhận diện QR code trong vùng bbox sử dụng ZXing
     * @param sourceImage Ảnh gốc
     * @param bbox Vùng bbox cần quét
     * @return QR code được tìm thấy hoặc null
     */
    public String detectQrCodeInRegionZXing(BufferedImage sourceImage, BoundingBox bbox) {
        try {
            // Cắt ảnh theo bbox
            BufferedImage croppedImage = cropImageToBBox(sourceImage, bbox);
            
            // Sử dụng ZXing để detect QR code
            LuminanceSource source = new BufferedImageLuminanceSource(croppedImage);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS, List.of(BarcodeFormat.QR_CODE));
            
            MultiFormatReader reader = new MultiFormatReader();
            Result result = reader.decode(bitmap, hints);
            
            String decodedText = result.getText();
            log.info("QR Code detected in bbox {} (ZXing): {}", bbox, decodedText);
            return decodedText;
            
        } catch (NotFoundException e) {
            log.debug("No QR code found in bbox {} using ZXing", bbox);
            return null;
        } catch (Exception e) {
            log.error("Error detecting QR code in bbox {} with ZXing: {}", bbox, e.getMessage());
            return null;
        }
    }

    /**
     * Nhận diện barcode trong vùng bbox sử dụng ZXing
     * @param sourceImage Ảnh gốc
     * @param bbox Vùng bbox cần quét
     * @return Barcode được tìm thấy hoặc null
     */
    public String detectBarcodeInRegion(BufferedImage sourceImage, BoundingBox bbox) {
        try {
            // Cắt ảnh theo bbox
            BufferedImage croppedImage = cropImageToBBox(sourceImage, bbox);
            
            // Sử dụng ZXing để detect barcode
            LuminanceSource source = new BufferedImageLuminanceSource(croppedImage);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            
            // Hỗ trợ nhiều loại barcode
            hints.put(DecodeHintType.POSSIBLE_FORMATS, List.of(
                BarcodeFormat.CODE_128,
                BarcodeFormat.CODE_39,
                BarcodeFormat.EAN_13,
                BarcodeFormat.EAN_8,
                BarcodeFormat.UPC_A,
                BarcodeFormat.UPC_E,
                BarcodeFormat.CODABAR,
                BarcodeFormat.ITF,
                BarcodeFormat.RSS_14,
                BarcodeFormat.RSS_EXPANDED,
                BarcodeFormat.DATA_MATRIX,
                BarcodeFormat.PDF_417
            ));
            
            MultiFormatReader reader = new MultiFormatReader();
            Result result = reader.decode(bitmap, hints);
            
            String decodedText = result.getText();
            BarcodeFormat format = result.getBarcodeFormat();
            log.info("Barcode detected in bbox {} - Format: {}, Content: {}", bbox, format, decodedText);
            return decodedText;
            
        } catch (NotFoundException e) {
            log.debug("No barcode found in bbox {}", bbox);
            return null;
        } catch (Exception e) {
            log.error("Error detecting barcode in bbox {}: {}", bbox, e.getMessage());
            return null;
        }
    }

    /**
     * Nhận diện tất cả các loại mã trong vùng bbox
     * @param sourceImage Ảnh gốc
     * @param bbox Vùng bbox cần quét
     * @return Map chứa kết quả với key là loại mã và value là nội dung
     */
    public Map<String, List<String>> detectAllCodesInRegion(BufferedImage sourceImage, BoundingBox bbox) {
        Map<String, List<String>> results = new HashMap<>();
        
        log.info("Detecting codes in bbox: {}", bbox);
        
        // Detect QR codes với BoofCV
        List<String> qrCodesBoofCV = detectQrCodeInRegionBoofCV(sourceImage, bbox);
        if (!qrCodesBoofCV.isEmpty()) {
            results.put("QR_CODE_BOOFCV", qrCodesBoofCV);
        }
        
        // Detect QR codes với ZXing
        String qrCodeZXing = detectQrCodeInRegionZXing(sourceImage, bbox);
        if (qrCodeZXing != null) {
            results.put("QR_CODE_ZXING", List.of(qrCodeZXing));
        }
        
        // Detect Barcode
        String barcode = detectBarcodeInRegion(sourceImage, bbox);
        if (barcode != null) {
            results.put("BARCODE", List.of(barcode));
        }
        
        log.info("Total codes detected in bbox {}: {}", bbox, results.size());
        return results;
    }

    /**
     * Nhận diện mã trong nhiều vùng bbox
     * @param sourceImage Ảnh gốc
     * @param bboxes List các vùng bbox cần quét
     * @return Map với key là index của bbox và value là kết quả detect
     */
    public Map<Integer, Map<String, List<String>>> detectCodesInMultipleRegions(
            BufferedImage sourceImage, List<BoundingBox> bboxes) {
        
        Map<Integer, Map<String, List<String>>> results = new HashMap<>();
        
        log.info("Detecting codes in {} bbox regions", bboxes.size());
        
        for (int i = 0; i < bboxes.size(); i++) {
            BoundingBox bbox = bboxes.get(i);
            log.debug("Processing bbox {}: {}", i, bbox);
            
            Map<String, List<String>> regionResults = detectAllCodesInRegion(sourceImage, bbox);
            if (!regionResults.isEmpty()) {
                results.put(i, regionResults);
                log.info("Found codes in bbox {} ({}): {}", i, bbox, regionResults.keySet());
            }
        }
        
        log.info("Completed detection in {} regions, found codes in {} regions", 
                bboxes.size(), results.size());
        
        return results;
    }

    /**
     * Tạo bbox từ tọa độ center và kích thước
     * @param centerX Tọa độ x của tâm
     * @param centerY Tọa độ y của tâm  
     * @param width Chiều rộng
     * @param height Chiều cao
     * @return BoundingBox được tạo
     */
    public static BoundingBox createBBoxFromCenter(int centerX, int centerY, int width, int height) {
        int x = centerX - width / 2;
        int y = centerY - height / 2;
        return new BoundingBox(x, y, width, height);
    }

    /**
     * Tạo bbox từ 2 điểm góc
     * @param x1 Tọa độ x điểm thứ nhất
     * @param y1 Tọa độ y điểm thứ nhất
     * @param x2 Tọa độ x điểm thứ hai
     * @param y2 Tọa độ y điểm thứ hai
     * @return BoundingBox được tạo
     */
    public static BoundingBox createBBoxFromPoints(int x1, int y1, int x2, int y2) {
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);
        return new BoundingBox(x, y, width, height);
    }

    /**
     * Tạo một lưới các bbox để quét toàn bộ ảnh
     * @param imageWidth Chiều rộng ảnh
     * @param imageHeight Chiều cao ảnh
     * @param gridCols Số cột trong lưới
     * @param gridRows Số hàng trong lưới
     * @param overlap Phần chồng lấp giữa các bbox (0.0 - 1.0)
     * @return List các bbox tạo thành lưới
     */
    public static List<BoundingBox> createGridBBoxes(int imageWidth, int imageHeight, 
                                                    int gridCols, int gridRows, double overlap) {
        List<BoundingBox> bboxes = new ArrayList<>();
        
        double stepX = imageWidth / (double) gridCols;
        double stepY = imageHeight / (double) gridRows;
        
        double bboxWidth = stepX * (1.0 + overlap);
        double bboxHeight = stepY * (1.0 + overlap);
        
        for (int row = 0; row < gridRows; row++) {
            for (int col = 0; col < gridCols; col++) {
                int x = (int) (col * stepX - (bboxWidth - stepX) / 2);
                int y = (int) (row * stepY - (bboxHeight - stepY) / 2);
                
                BoundingBox bbox = new BoundingBox(x, y, (int) bboxWidth, (int) bboxHeight)
                    .clampToImage(imageWidth, imageHeight);
                
                if (bbox.getWidth() > 0 && bbox.getHeight() > 0) {
                    bboxes.add(bbox);
                }
            }
        }
        
        return bboxes;
    }
}
