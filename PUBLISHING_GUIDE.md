# QR Vision Service - Publishing Guide

Hướng dẫn đẩy package lên PyPI để mọi người có thể `pip install`.

## 🚀 Các bước thực hiện

### 1. Setup môi trường

```bash
# Install build tools
pip install build twine

# Tạo tài khoản PyPI tại: https://pypi.org/account/register/
# Tạo tài khoản TestPyPI tại: https://test.pypi.org/account/register/
```

### 2. Chuẩn bị package

```bash
# Build JAR file trước
mvnw clean package -DskipTests

# Kiểm tra cấu trúc
python publish.py --build-only
```

### 3. Test trên TestPyPI

```bash
# Upload lên TestPyPI để test
python publish.py --test

# Test cài đặt từ TestPyPI
pip install --index-url https://test.pypi.org/simple/ qr-vision-service
```

### 4. Publish chính thức

```bash
# Upload lên PyPI chính thức
python publish.py

# Sau đó mọi người có thể:
pip install qr-vision-service
```

## 📁 Cấu trúc package

```
qr_vision_service/
├── __init__.py          # Package entry point
├── service.py           # Main QR service
├── cli.py              # Command line interface  
└── vision.jar          # Java backend

pyproject.toml          # Package metadata
README.md              # Package documentation
LICENSE                # MIT license
publish.py             # Build & publish script
```

## 🎯 Sau khi publish

Người dùng có thể sử dụng:

```bash
# Cài đặt
pip install qr-vision-service

# Sử dụng trong Python
python -c "
from qr_vision_service import create_qr_service
service = create_qr_service()
result = service.generate_qr_code('Hello!', 'test.png')
print(result)
"

# Sử dụng CLI
qr-vision generate "Hello World!" output.png
qr-vision decode image.png
```

## 🔧 Maintenance

### Update version

1. Sửa version trong `pyproject.toml`
2. Sửa version trong `qr_vision_service/__init__.py`
3. Build và publish lại

### Debugging

```bash
# Kiểm tra package info
pip show qr-vision-service

# Xem files trong package
pip show --files qr-vision-service

# Test local installation
pip install -e .
```

## 📋 Checklist trước khi publish

- [ ] JAR file đã được build
- [ ] Tests đã pass
- [ ] README.md đã update
- [ ] Version number đã tăng
- [ ] License file exists
- [ ] Test trên TestPyPI trước
- [ ] CLI commands hoạt động
- [ ] Import statements work

## 🎉 Kết quả

Sau khi publish thành công, package sẽ có sẵn tại:
- PyPI: https://pypi.org/project/qr-vision-service/
- Cài đặt: `pip install qr-vision-service`
