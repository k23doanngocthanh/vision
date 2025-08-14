# QR Code Service Documentation

Một Python service hoàn chỉnh cho việc tạo, giải mã QR code và barcode với khả năng nhận diện vùng (region detection).

## Tính năng chính

- ✅ **Tạo QR code** với nhiều định dạng (PNG, JPG)
- ✅ **Giải mã QR/Barcode** với nhiều engine (ZXing, BoofCV)
- ✅ **Nhận diện vùng** (Region-based detection) 
- ✅ **Xử lý batch** cho nhiều file cùng lúc
- ✅ **Grid scanning** để quét có hệ thống
- ✅ **Tự động phát hiện Java** JDK 17+
- ✅ **Error handling** toàn diện
- ✅ **Logging** linh hoạt

## Cài đặt và Setup

### 1. Yêu cầu hệ thống
- Python 3.7+
- JDK 17+ (tự động phát hiện)
- File `vision.jar` (được build từ Maven project)

### 2. Build JAR file
```bash
# Build project
.\mvnw.cmd clean package -DskipTests

# Copy JAR file 
cp target/vision-0.0.1-SNAPSHOT.jar vision.jar
```

### 3. Import service
```python
from qr_service import QRCodeService, create_qr_service
```

## Cách sử dụng cơ bản

### 1. Khởi tạo service

```python
# Cách 1: Sử dụng factory function (khuyến nghị)
service = create_qr_service(
    jar_path="vision.jar",
    auto_find_java=True,
    log_level="INFO"
)

# Cách 2: Khởi tạo trực tiếp
service = QRCodeService(jar_path="vision.jar")
```

### 2. Tạo QR code

```python
# Tạo QR code đơn giản
result = service.generate_qr_code(
    text="Hello World!",
    output_file="hello.png",
    width=300,
    height=300,
    format="PNG"
)

if result["success"]:
    print("QR code đã được tạo thành công!")
else:
    print(f"Lỗi: {result['error']}")
```

### 3. Giải mã QR code/Barcode

```python
# Giải mã với tất cả engine
result = service.decode_image("hello.png", mode="all")

if result["success"]:
    codes = result["detected_codes"]
    for engine, detected in codes.items():
        print(f"{engine}: {detected}")
```

### 4. Nhận diện vùng (Region Detection)

```python
# Giải mã từ vùng cụ thể
result = service.decode_region(
    image_file="image.png",
    x=100, y=100,     # Tọa độ góc trên-trái
    width=200, height=200,  # Kích thước vùng
    mode="all"
)

if result["success"]:
    print("Đã tìm thấy QR code trong vùng!")
```

## Các tính năng nâng cao

### 1. Xử lý batch

```python
# Tạo nhiều QR code cùng lúc
texts_and_files = [
    ("Email: test@example.com", "qr_email.png"),
    ("Phone: +84123456789", "qr_phone.png"),
    ("Website: https://example.com", "qr_web.png")
]

batch_result = service.generate_qr_codes_batch(
    texts_and_files, 
    width=300, 
    height=300
)

print(f"Đã tạo {batch_result['successful']}/{batch_result['total']} QR codes")
```

```python
# Giải mã nhiều file cùng lúc
image_files = ["qr1.png", "qr2.png", "qr3.png"]
batch_result = service.decode_images_batch(image_files, mode="all")

print(f"Tìm thấy {batch_result['total_codes_detected']} codes")
```

### 2. Grid Scanning

```python
# Quét có hệ thống với lưới
result = service.decode_with_grid_scan(
    image_file="document.png",
    grid_cols=3,      # 3 cột
    grid_rows=3,      # 3 hàng
    mode="all",
    overlap_percent=0.1  # Overlap 10%
)

if result["success"]:
    print(f"Grid scan tìm thấy {result['total_codes_detected']} codes")
```

### 3. Nhiều vùng cùng lúc

```python
# Định nghĩa nhiều vùng
regions = [
    (0, 0, 300, 300),        # Góc trên-trái
    (300, 0, 300, 300),      # Góc trên-phải
    (0, 300, 300, 300),      # Góc dưới-trái
    (300, 300, 300, 300)     # Góc dưới-phải
]

result = service.decode_multiple_regions("image.png", regions, mode="all")
print(f"Xử lý {result['total_regions']} vùng, tìm thấy {result['total_codes_detected']} codes")
```

### 4. Tạo lưới tự động

```python
# Tạo lưới tự động cho image
regions = service.create_grid_regions(
    image_width=1200,
    image_height=800,
    grid_cols=4,
    grid_rows=3,
    overlap_percent=0.15
)

print(f"Đã tạo {len(regions)} vùng quét")
```

## Sử dụng trong ứng dụng

### 1. Tích hợp vào class

```python
class DocumentProcessor:
    def __init__(self):
        self.qr_service = create_qr_service(log_level="WARNING")
    
    def process_document(self, document_path: str):
        # Quét tài liệu tìm QR codes
        result = self.qr_service.decode_with_grid_scan(
            document_path, 
            grid_cols=3, 
            grid_rows=3
        )
        
        return result["total_codes_detected"]
    
    def create_id_qr(self, user_id: str, output_path: str):
        # Tạo QR code cho ID
        return self.qr_service.generate_qr_code(
            f"USER_ID:{user_id}", 
            output_path
        )

# Sử dụng
processor = DocumentProcessor()
codes_found = processor.process_document("scan_me.png")
print(f"Tìm thấy {codes_found} QR codes")
```

### 2. Web service integration

```python
from flask import Flask, request, jsonify
from qr_service import create_qr_service

app = Flask(__name__)
qr_service = create_qr_service()

@app.route('/generate', methods=['POST'])
def generate_qr():
    data = request.json
    result = qr_service.generate_qr_code(
        text=data['text'],
        output_file=f"qr_{data['id']}.png",
        width=data.get('width', 300),
        height=data.get('height', 300)
    )
    return jsonify(result)

@app.route('/decode', methods=['POST'])
def decode_qr():
    # Upload file và decode
    # ... implementation ...
    pass
```

## Cấu hình và Tùy chỉnh

### 1. Logging

```python
# Thay đổi mức độ logging
service.set_log_level("DEBUG")  # DEBUG, INFO, WARNING, ERROR

# Tạo service với log level tùy chỉnh
service = create_qr_service(log_level="ERROR")
```

### 2. Java Configuration

```python
# Tự động tìm Java (khuyến nghị)
service = QRCodeService(auto_find_java=True)

# Chỉ định Java thủ công
service = QRCodeService(auto_find_java=False)
service.java_executable = "/path/to/java"
```

### 3. Kiểm tra thông tin service

```python
info = service.get_service_info()
print(json.dumps(info, indent=2))

# Output:
# {
#   "service": "QRCodeService",
#   "version": "1.0.0",
#   "jar_path": "vision.jar",
#   "jar_exists": true,
#   "java_executable": "java",
#   "java_version": 17,
#   "supported_formats": ["PNG", "JPG"],
#   "supported_modes": ["all", "qr", "qr-zxing", "qr-boofcv", "barcode"],
#   "features": [...]
# }
```

## Modes và Options

### Decoding Modes
- `"all"` - Sử dụng tất cả engine (ZXing + BoofCV)
- `"qr"` - Chỉ QR codes với engine mặc định
- `"qr-zxing"` - QR codes với ZXing engine
- `"qr-boofcv"` - QR codes với BoofCV engine  
- `"barcode"` - Chỉ barcodes (Code128, Code39, EAN, etc.)

### Image Formats
- `"PNG"` - Định dạng PNG (khuyến nghị)
- `"JPG"` - Định dạng JPEG

### Error Handling

```python
try:
    result = service.generate_qr_code("test", "output.png")
    if not result["success"]:
        print(f"Lỗi: {result['error']}")
        
except FileNotFoundError:
    print("Không tìm thấy JAR file")
except RuntimeError:
    print("Không tìm thấy Java phù hợp")
except Exception as e:
    print(f"Lỗi không xác định: {e}")
```

## Examples

Xem file `examples_service.py` để có các ví dụ chi tiết về:
- Basic usage
- Batch operations  
- Region detection
- Service configuration
- Error handling
- Module integration

## Performance Tips

1. **Sử dụng region detection** thay vì quét toàn bộ ảnh
2. **Batch processing** cho nhiều file
3. **Grid scanning** cho documents lớn
4. **Chọn mode phù hợp** (qr-zxing nhanh hơn qr-boofcv)
5. **Cache service instance** thay vì tạo mới

## Troubleshooting

### Java không tìm thấy
```bash
# Cài đặt JDK 17+
# Windows: Download từ Oracle/OpenJDK
# Linux: sudo apt install openjdk-17-jdk
# MacOS: brew install openjdk@17

# Set JAVA_HOME
export JAVA_HOME=/path/to/jdk-17
```

### JAR file không tồn tại
```bash
# Build lại project
.\mvnw.cmd clean package -DskipTests
```

### Lỗi encoding
Service tự động xử lý UTF-8, nhưng nếu gặp vấn đề:
```python
# Đảm bảo text input là UTF-8
text = "Tiếng Việt".encode('utf-8').decode('utf-8')
```

## License & Support

- MIT License
- Support: GitHub Issues
- Version: 1.0.0
