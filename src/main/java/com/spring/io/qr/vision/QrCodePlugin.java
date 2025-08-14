package com.spring.io.qr.vision;

import boofcv.abst.fiducial.QrCodeDetector;
import boofcv.factory.fiducial.ConfigQrCode;
import boofcv.factory.fiducial.FactoryFiducial;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.GrayU8;
import boofcv.alg.fiducial.qrcode.QrCode;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Plugin xử lý QR Code và Barcode
 * Chức năng:
 * - Tạo mã QR code
 * - Nhận diện và giải mã QR code
 * - Nhận diện và giải mã Barcode
 */
@Slf4j
@Component
public class QrCodePlugin {

    /**
     * Tạo mã QR code từ text
     * @param text Nội dung cần encode
     * @param width Chiều rộng
     * @param height Chiều cao
     * @return BufferedImage chứa QR code
     */
    public BufferedImage generateQrCode(String text, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);
            
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height, hints);
            BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
            
            log.info("QR Code generated successfully for text: {}", text.substring(0, Math.min(50, text.length())));
            return qrImage;
        } catch (WriterException e) {
            log.error("Error generating QR code: {}", e.getMessage());
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }

    /**
     * Lưu QR code vào file
     * @param text Nội dung cần encode
     * @param width Chiều rộng
     * @param height Chiều cao
     * @param filePath Đường dẫn file output
     * @param format Format ảnh (PNG, JPG)
     */
    public void saveQrCodeToFile(String text, int width, int height, String filePath, String format) {
        try {
            BufferedImage qrImage = generateQrCode(text, width, height);
            File outputFile = new File(filePath);
            ImageIO.write(qrImage, format, outputFile);
            log.info("QR Code saved to: {}", filePath);
        } catch (IOException e) {
            log.error("Error saving QR code to file: {}", e.getMessage());
            throw new RuntimeException("Failed to save QR code", e);
        }
    }

    /**
     * Chuyển QR code thành byte array
     * @param text Nội dung cần encode
     * @param width Chiều rộng
     * @param height Chiều cao
     * @param format Format ảnh
     * @return byte array của ảnh QR code
     */
    public byte[] generateQrCodeBytes(String text, int width, int height, String format) {
        try {
            BufferedImage qrImage = generateQrCode(text, width, height);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(qrImage, format, baos);
            return baos.toByteArray();
        } catch (IOException e) {
            log.error("Error converting QR code to bytes: {}", e.getMessage());
            throw new RuntimeException("Failed to convert QR code to bytes", e);
        }
    }

    /**
     * Nhận diện và giải mã QR code sử dụng BoofCV
     * @param input BufferedImage chứa QR code
     * @return List các nội dung QR code được detect
     */
    public List<String> detectAndDecodeQrCodeBoofCV(BufferedImage input) {
        List<String> results = new ArrayList<>();
        try {
            ConfigQrCode config = new ConfigQrCode();
            GrayU8 gray = ConvertBufferedImage.convertFrom(input, (GrayU8) null);
            QrCodeDetector<GrayU8> detector = FactoryFiducial.qrcode(config, GrayU8.class);
            detector.process(gray);

            List<QrCode> detections = detector.getDetections();
            
            for (QrCode detection : detections) {
                String message = detection.message;
                results.add(message);
                log.info("QR Code detected (BoofCV): {}", message);
            }
            
            if (results.isEmpty()) {
                log.warn("No QR codes detected using BoofCV");
            }
            
        } catch (Exception e) {
            log.error("Error detecting QR code with BoofCV: {}", e.getMessage());
        }
        return results;
    }

    /**
     * Nhận diện và giải mã QR code sử dụng ZXing
     * @param input BufferedImage chứa QR code
     * @return Nội dung QR code hoặc null nếu không detect được
     */
    public String detectAndDecodeQrCodeZXing(BufferedImage input) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(input);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS, List.of(BarcodeFormat.QR_CODE));
            
            MultiFormatReader reader = new MultiFormatReader();
            Result result = reader.decode(bitmap, hints);
            
            String decodedText = result.getText();
            log.info("QR Code detected (ZXing): {}", decodedText);
            return decodedText;
            
        } catch (NotFoundException e) {
            log.warn("No QR code found in image using ZXing");
            return null;
        } catch (Exception e) {
            log.error("Error detecting QR code with ZXing: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Nhận diện và giải mã barcode sử dụng ZXing
     * @param input BufferedImage chứa barcode
     * @return Nội dung barcode hoặc null nếu không detect được
     */
    public String detectAndDecodeBarcode(BufferedImage input) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(input);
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
            log.info("Barcode detected - Format: {}, Content: {}", format, decodedText);
            return decodedText;
            
        } catch (NotFoundException e) {
            log.warn("No barcode found in image");
            return null;
        } catch (Exception e) {
            log.error("Error detecting barcode: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Nhận diện và giải mã tất cả các loại mã (QR + Barcode)
     * @param input BufferedImage đầu vào
     * @return Map chứa kết quả với key là loại mã và value là nội dung
     */
    public Map<String, List<String>> detectAllCodes(BufferedImage input) {
        Map<String, List<String>> results = new HashMap<>();
        
        // Detect QR codes với BoofCV
        List<String> qrCodesBoofCV = detectAndDecodeQrCodeBoofCV(input);
        if (!qrCodesBoofCV.isEmpty()) {
            results.put("QR_CODE_BOOFCV", qrCodesBoofCV);
        }
        
        // Detect QR codes với ZXing
        String qrCodeZXing = detectAndDecodeQrCodeZXing(input);
        if (qrCodeZXing != null) {
            results.put("QR_CODE_ZXING", List.of(qrCodeZXing));
        }
        
        // Detect Barcode
        String barcode = detectAndDecodeBarcode(input);
        if (barcode != null) {
            results.put("BARCODE", List.of(barcode));
        }
        
        log.info("Total codes detected: {}", results.size());
        return results;
    }

    /**
     * Đọc và xử lý ảnh từ file
     * @param filePath Đường dẫn file ảnh
     * @return Map chứa tất cả các mã được detect
     */
    public Map<String, List<String>> processImageFile(String filePath) {
        try {
            BufferedImage image = ImageIO.read(new File(filePath));
            if (image == null) {
                throw new IllegalArgumentException("Cannot read image from: " + filePath);
            }
            log.info("Processing image file: {}", filePath);
            return detectAllCodes(image);
        } catch (IOException e) {
            log.error("Error reading image file: {}", e.getMessage());
            throw new RuntimeException("Failed to read image file", e);
        }
    }
}
