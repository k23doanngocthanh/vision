# 🚀 Hướng dẫn Publish lên PyPI

Package đã sẵn sàng để publish! Đây là các bước cuối cùng:

## 📋 Pre-publish Checklist

✅ Package đã build thành công  
✅ CLI command hoạt động  
✅ Import package works  
✅ JAR file included trong wheel  
✅ License và metadata đầy đủ  
✅ No warnings trong build  

## 🔑 Setup PyPI Account

1. **Tạo tài khoản PyPI**: https://pypi.org/account/register/
2. **Tạo tài khoản TestPyPI**: https://test.pypi.org/account/register/
3. **Tạo API tokens**:
   - PyPI: https://pypi.org/manage/account/token/
   - TestPyPI: https://test.pypi.org/manage/account/token/

## 🧪 Test Upload (TestPyPI)

```bash
# Upload lên TestPyPI để test
python -m twine upload --repository testpypi dist/*

# Username: __token__
# Password: [your-testpypi-token]
```

Test cài đặt từ TestPyPI:
```bash
pip install --index-url https://test.pypi.org/simple/ qr-vision-service
```

## 📤 Production Upload (PyPI)

```bash
# Upload lên PyPI chính thức
python -m twine upload dist/*

# Username: __token__  
# Password: [your-pypi-token]
```

## 🎯 Sau khi publish

Mọi người có thể sử dụng:

```bash
# Cài đặt
pip install qr-vision-service

# Sử dụng Python
from qr_vision_service import create_qr_service
service = create_qr_service()
result = service.generate_qr_code("Hello World!", "output.png")

# Sử dụng CLI  
qr-vision generate "Hello!" output.png
qr-vision decode image.png
qr-vision region image.png 100 100 200 200
```

## 📊 Package Info

- **Name**: `qr-vision-service`
- **Version**: `1.0.0`
- **Size**: ~35MB (includes Java backend)
- **Python**: >=3.7
- **Dependencies**: pillow
- **CLI**: `qr-vision` command

## 🔄 Future Updates

Để update version:

1. Sửa version trong `pyproject.toml`
2. Sửa version trong `qr_vision_service/__init__.py`  
3. Build lại: `python -m build`
4. Upload: `python -m twine upload dist/*`

## 🎉 Ready to Go!

Package đã hoàn toàn sẵn sàng để publish lên PyPI! 

Chỉ cần chạy:
```bash
python -m twine upload dist/*
```

Và nhập PyPI token khi được hỏi.

---

**Chúc mừng! Bạn sắp có package Python đầu tiên trên PyPI! 🎊**
