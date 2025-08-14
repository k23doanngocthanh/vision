#!/usr/bin/env python3
"""
Quick Demo: QR Code Service Usage
Cách sử dụng QRCodeService như một service bình thường trong Python
"""

from qr_service import create_qr_service
import json

def main():
    print("🚀 QR Code Service Demo")
    print("=" * 40)
    
    # 1. Khởi tạo service (1 lần duy nhất trong app)
    service = create_qr_service(log_level="WARNING")  # Ít log hơn
    
    # 2. Tạo QR code
    print("\n📝 Tạo QR code...")
    result = service.generate_qr_code(
        text="Xin chào từ QR Service!",
        output_file="demo.png",
        width=300,
        height=300
    )
    
    if result["success"]:
        print("✅ Tạo QR thành công: demo.png")
        
        # 3. Giải mã QR code
        print("\n🔍 Giải mã QR code...")
        decode_result = service.decode_image("demo.png", mode="all")
        
        if decode_result["success"]:
            print("✅ Giải mã thành công!")
            codes = decode_result["detected_codes"]
            for engine, detected in codes.items():
                if detected:
                    print(f"   {engine}: {detected[0]}")
        
        # 4. Nhận diện vùng (region detection)
        print("\n🎯 Nhận diện vùng...")
        region_result = service.decode_region(
            image_file="demo.png",
            x=50, y=50, width=200, height=200,  # Vùng trung tâm
            mode="qr-zxing"
        )
        
        if region_result["success"]:
            print("✅ Nhận diện vùng thành công!")
    
    # 5. Batch processing
    print("\n📦 Xử lý batch...")
    texts_and_files = [
        ("Email: hello@example.com", "batch1.png"),
        ("Phone: +84123456789", "batch2.png"),
        ("Web: https://example.com", "batch3.png")
    ]
    
    batch_result = service.generate_qr_codes_batch(texts_and_files)
    print(f"✅ Batch: {batch_result['successful']}/{batch_result['total']} thành công")
    
    # 6. Service info
    print("\n📊 Thông tin service:")
    info = service.get_service_info()
    print(f"   Java version: {info['java_version']}")
    print(f"   Features: {len(info['features'])}")
    print(f"   Modes: {', '.join(info['supported_modes'])}")
    
    print("\n🎉 Demo hoàn thành!")


# Sử dụng trong class
class MyApp:
    def __init__(self):
        # Khởi tạo service 1 lần
        self.qr_service = create_qr_service(log_level="ERROR")
    
    def create_user_qr(self, user_id: str, name: str):
        """Tạo QR cho user"""
        data = f"USER:{user_id}:{name}"
        filename = f"user_{user_id}.png"
        
        result = self.qr_service.generate_qr_code(data, filename)
        return result["success"]
    
    def scan_document(self, image_path: str):
        """Quét document tìm QR codes"""
        result = self.qr_service.decode_with_grid_scan(
            image_path, 
            grid_cols=2, grid_rows=2,
            mode="all"
        )
        return result["total_codes_detected"]


if __name__ == "__main__":
    # Demo cơ bản
    main()
    
    print("\n" + "="*40)
    print("🏢 Demo trong class:")
    
    # Demo sử dụng trong class
    app = MyApp()
    
    # Tạo QR cho user
    success = app.create_user_qr("123", "John Doe")
    print(f"   Tạo QR user: {'✅' if success else '❌'}")
    
    # Quét document
    if success:
        codes_found = app.scan_document("user_123.png")
        print(f"   Quét document: {codes_found} codes")
    
    print("✨ Hoàn thành!")
