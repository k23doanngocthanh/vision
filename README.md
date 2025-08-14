# QR Code & Barcode Vision Tool

Một công cụ mạnh mẽ để tạo, nhận diện và giải mã QR code và Barcode, được xây dựng bằng Spring Boot với hỗ trợ BoofCV và ZXing.

## 🚀 Tính năng

- ✅ **Tạo QR Code**: Tạo QR code từ text với nhiều định dạng (PNG, JPG)
- ✅ **Nhận diện QR Code**: Sử dụng BoofCV và ZXing engines
- ✅ **Giải mã Barcode**: Hỗ trợ nhiều loại barcode (CODE_128, EAN, UPC, v.v.)
- ✅ **Web Interface**: Giao diện web thân thiện
- ✅ **CLI Interface**: Command line interface
- ✅ **Python Wrapper**: Script Python dễ sử dụng
- ✅ **REST API**: API endpoints cho tích hợp

## 🛠️ Cài đặt và Build

### Prerequisites
- Java 17+
- Maven (hoặc sử dụng Maven wrapper đi kèm)
- Python 3.6+ (cho Python wrapper)

### Build JAR file

#### Windows:
```bash
build.bat
```

#### Linux/macOS:
```bash
chmod +x build.sh
./build.sh
```

Hoặc build thủ công:
```bash
./mvnw clean package -DskipTests
cp target/vision-0.0.1-SNAPSHOT.jar vision.jar
```

## 📖 Cách sử dụng

### 1. Command Line Interface (CLI)

#### Tạo QR Code:
```bash
# Cơ bản
java -jar vision.jar generate "Hello World" output.png

# Với tùy chọn
java -jar vision.jar generate "https://github.com" qr.png 400 400 PNG
```

#### Giải mã QR Code/Barcode:
```bash
# Giải mã tất cả
java -jar vision.jar decode image.png

# Chỉ QR code (ZXing)
java -jar vision.jar decode image.png qr-zxing

# Chỉ QR code (BoofCV)
java -jar vision.jar decode image.png qr-boofcv

# Chỉ Barcode
java -jar vision.jar decode image.png barcode
```

#### Khởi động Web Server:
```bash
java -jar vision.jar server
# Truy cập: http://localhost:8080
```

### 2. Python Wrapper

#### Cài đặt Python dependencies:
```bash
pip install requests  # Nếu cần gọi REST API
```

#### Sử dụng Python wrapper:

```python
from qr_tool import QRCodeTool

# Khởi tạo tool
tool = QRCodeTool("vision.jar")

# Tạo QR code
result = tool.generate_qr_code(
    text="https://example.com",
    output_file="my_qr.png",
    width=400,
    height=400,
    format="PNG"
)
print(result)

# Giải mã ảnh
result = tool.decode_image("my_qr.png", mode="all")
print(result)

# Chỉ giải mã QR code
result = tool.decode_qr_code("my_qr.png", engine="zxing")
print(result)

# Chỉ giải mã Barcode
result = tool.decode_barcode("barcode.png")
print(result)
```

#### Command line với Python:
```bash
# Tạo QR code
python qr_tool.py generate "Hello Python" output.png --width 500 --height 500

# Giải mã
python qr_tool.py decode image.png --mode all

# Chạy examples
python qr_tool.py example
```

### 3. Web Interface

Khởi động server và truy cập:
```bash
java -jar vision.jar server
```
Mở trình duyệt: http://localhost:8080

### 4. REST API

#### Tạo QR Code:
```bash
# GET request
curl "http://localhost:8080/api/qr/generate?text=Hello&width=300&height=300" -o qr.png

# Với format tùy chọn
curl "http://localhost:8080/api/qr/generate/jpg?text=Hello" -o qr.jpg
```

#### Upload và Decode:
```bash
# Decode tất cả
curl -X POST -F "file=@image.png" http://localhost:8080/api/qr/decode

# Chỉ QR code (ZXing)
curl -X POST -F "file=@image.png" http://localhost:8080/api/qr/decode/qr/zxing

# Chỉ QR code (BoofCV)
curl -X POST -F "file=@image.png" http://localhost:8080/api/qr/decode/qr/boofcv

# Chỉ Barcode
curl -X POST -F "file=@image.png" http://localhost:8080/api/qr/decode/barcode
```

## 📋 Ví dụ nâng cao

### Tạo QR code cho các loại dữ liệu khác nhau:

```bash
# URL
java -jar vision.jar generate "https://google.com" qr_url.png

# Email
java -jar vision.jar generate "mailto:test@example.com?subject=Hello" qr_email.png

# Số điện thoại
java -jar vision.jar generate "tel:+84123456789" qr_phone.png

# SMS
java -jar vision.jar generate "sms:+84123456789?body=Hello" qr_sms.png

# WiFi
java -jar vision.jar generate "WIFI:T:WPA;S:MyNetwork;P:MyPassword;;" qr_wifi.png

# Tiếng Việt có dấu
java -jar vision.jar generate "Xin chào! QR code tiếng Việt" qr_vietnamese.png
```

### Sử dụng Python cho xử lý batch:

```python
from qr_tool import QRCodeTool
import os

tool = QRCodeTool("vision.jar")

# Tạo nhiều QR code
urls = [
    "https://google.com",
    "https://github.com",
    "https://stackoverflow.com"
]

for i, url in enumerate(urls):
    result = tool.generate_qr_code(url, f"qr_{i}.png")
    if result.get("success"):
        print(f"✅ Created QR code for {url}")

# Giải mã nhiều ảnh
image_files = ["qr_0.png", "qr_1.png", "qr_2.png"]

for image_file in image_files:
    if os.path.exists(image_file):
        result = tool.decode_image(image_file)
        if result.get("success"):
            codes = result.get("detected_codes", {})
            print(f"📱 {image_file}: {codes}")
```

## 🔧 Configuration

### Cấu hình application.properties:

```properties
# Server port
server.port=8080

# File upload settings
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Logging
logging.level.com.spring.io.qr.vision=INFO
```

### Tùy chỉnh QR Code settings:

Trong `QrCodePlugin.java`, bạn có thể tùy chỉnh:
- Kích thước margin
- Character encoding
- Error correction level
- Các hint khác của ZXing

## 🧪 Testing

```bash
# Chạy tests
./mvnw test

# Test CLI
java -jar vision.jar help
java -jar vision.jar generate "test" test.png
java -jar vision.jar decode test.png

# Test Python wrapper
python qr_tool.py example
```

## 📚 Dependencies

### Java:
- Spring Boot 3.5.4
- BoofCV 0.41
- ZXing 3.5.3
- Lombok
- Jackson

### Python:
- Python 3.6+
- subprocess (built-in)
- json (built-in)
- argparse (built-in)

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open Pull Request

## 📄 License

Distributed under the MIT License.

## 🆘 Troubleshooting

### Lỗi thường gặp:

1. **"JAR file not found"**
   - Chạy build script trước: `build.bat` hoặc `build.sh`

2. **"Java command not found"**
   - Cài đặt Java 17+ và thêm vào PATH

3. **"Port 8080 already in use"**
   - Thay đổi port: `java -jar vision.jar server --server.port=8081`

4. **"Image file not found"**
   - Kiểm tra đường dẫn file ảnh
   - Đảm bảo file tồn tại và có quyền đọc

5. **"No codes detected"**
   - Kiểm tra chất lượng ảnh
   - Thử các engine khác nhau (BoofCV vs ZXing)
   - Đảm bảo ảnh chứa QR code/barcode rõ ràng

### Debug mode:

```bash
# Chạy với debug logging
java -jar vision.jar server --logging.level.com.spring.io.qr.vision=DEBUG
```
