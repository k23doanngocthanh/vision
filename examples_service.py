#!/usr/bin/env python3
"""
QR Code Service Usage Examples
Demonstrates how to use QRCodeService as a regular Python service
"""

import json
import os
from qr_service import QRCodeService, create_qr_service


def example_basic_usage():
    """Basic QR code service usage"""
    print("=== Basic QR Code Service Usage ===\n")
    
    # Create service instance
    service = create_qr_service(log_level="INFO")
    
    # Get service information
    info = service.get_service_info()
    print("Service Info:")
    print(json.dumps(info, indent=2))
    print()
    
    # Generate QR code
    print("1. Generating QR code...")
    result = service.generate_qr_code(
        text="https://github.com/spring-projects/spring-boot",
        output_file="service_example.png",
        width=400,
        height=400
    )
    
    if result["success"]:
        print("✅ QR code generated successfully!")
        
        # Decode the QR code
        print("\n2. Decoding QR code...")
        decode_result = service.decode_image("service_example.png", mode="all")
        
        if decode_result["success"]:
            print("✅ QR code decoded successfully!")
            codes = decode_result.get("detected_codes", {})
            for engine, detected in codes.items():
                print(f"  {engine}: {detected}")
        else:
            print(f"❌ Decode failed: {decode_result.get('error')}")
    else:
        print(f"❌ Generation failed: {result.get('error')}")


def example_batch_operations():
    """Demonstrate batch operations"""
    print("\n=== Batch Operations ===\n")
    
    service = create_qr_service(log_level="WARNING")  # Less verbose
    
    # Batch QR code generation
    print("1. Batch QR code generation...")
    texts_and_files = [
        ("mailto:contact@example.com", "qr_email.png"),
        ("tel:+84123456789", "qr_phone.png"),
        ("WIFI:T:WPA;S:MyWiFi;P:password123;;", "qr_wifi.png"),
        ("https://www.example.com", "qr_website.png"),
        ("Xin chào từ QR Service!", "qr_vietnamese.png")
    ]
    
    batch_result = service.generate_qr_codes_batch(texts_and_files, width=300, height=300)
    
    print(f"Batch generation result:")
    print(f"  Total: {batch_result['total']}")
    print(f"  Successful: {batch_result['successful']}")
    print(f"  Failed: {batch_result['failed']}")
    
    if batch_result["successful"] > 0:
        # Batch decoding
        print("\n2. Batch decoding...")
        image_files = [file for _, file in texts_and_files if os.path.exists(file)]
        
        decode_batch_result = service.decode_images_batch(image_files, mode="qr-zxing")
        
        print(f"Batch decode result:")
        print(f"  Files processed: {decode_batch_result['total_files']}")
        print(f"  Successful files: {decode_batch_result['successful_files']}")
        print(f"  Total codes detected: {decode_batch_result['total_codes_detected']}")


def example_region_detection():
    """Demonstrate region-based detection"""
    print("\n=== Region-Based Detection ===\n")
    
    service = create_qr_service()
    
    # First generate a test image
    test_image = "region_test.png"
    result = service.generate_qr_code("Region Detection Test", test_image, 600, 600)
    
    if not result["success"]:
        print("Failed to create test image")
        return
    
    print("1. Single region detection...")
    # Decode from specific region (center area)
    region_result = service.decode_region(
        image_file=test_image,
        x=150, y=150, width=300, height=300,
        mode="all"
    )
    
    if region_result["success"]:
        print("✅ Region detection successful!")
        codes = region_result.get("detected_codes", {})
        for engine, detected in codes.items():
            if detected:
                print(f"  {engine}: {detected}")
    
    print("\n2. Multiple regions detection...")
    # Define multiple regions to scan
    regions = [
        (0, 0, 300, 300),      # Top-left
        (300, 0, 300, 300),    # Top-right
        (0, 300, 300, 300),    # Bottom-left
        (300, 300, 300, 300),  # Bottom-right
        (150, 150, 300, 300)   # Center
    ]
    
    multi_result = service.decode_multiple_regions(test_image, regions, mode="qr")
    
    print(f"Multiple regions result:")
    print(f"  Regions processed: {multi_result['total_regions']}")
    print(f"  Successful: {multi_result['successful_regions']}")
    print(f"  Total codes: {multi_result['total_codes_detected']}")
    
    print("\n3. Grid scanning...")
    # Systematic grid scanning
    grid_result = service.decode_with_grid_scan(
        image_file=test_image,
        grid_cols=2, grid_rows=2,
        mode="all",
        overlap_percent=0.1
    )
    
    if grid_result["success"]:
        print("✅ Grid scanning completed!")
        grid_info = grid_result.get("grid_info", {})
        print(f"  Grid: {grid_info.get('grid_size', {})}")
        print(f"  Total codes found: {grid_result['total_codes_detected']}")


def example_service_configuration():
    """Demonstrate different service configurations"""
    print("\n=== Service Configuration Examples ===\n")
    
    # 1. Service with custom JAR path
    try:
        service1 = QRCodeService(jar_path="vision.jar", auto_find_java=True)
        print("✅ Service created with auto Java detection")
    except Exception as e:
        print(f"❌ Service creation failed: {e}")
    
    # 2. Service with manual Java path (if needed)
    try:
        service2 = QRCodeService(jar_path="vision.jar", auto_find_java=False)
        service2.java_executable = "java"  # Manual override
        print("✅ Service created with manual Java configuration")
    except Exception as e:
        print(f"❌ Manual service creation failed: {e}")
    
    # 3. Service with different log levels
    service3 = create_qr_service(log_level="DEBUG")
    service3.set_log_level("ERROR")  # Change log level
    print("✅ Service created with custom logging")
    
    # 4. Get detailed service information
    if 'service1' in locals():
        info = service1.get_service_info()
        print(f"\nService details:")
        print(f"  JAR exists: {info['jar_exists']}")
        print(f"  Java version: {info['java_version']}")
        print(f"  Features: {len(info['features'])}")


def example_error_handling():
    """Demonstrate error handling"""
    print("\n=== Error Handling ===\n")
    
    service = create_qr_service(log_level="ERROR")
    
    # 1. Invalid image file
    print("1. Testing with non-existent file...")
    result = service.decode_image("non_existent_file.png")
    print(f"Result: success={result['success']}, error='{result.get('error', 'None')}'")
    
    # 2. Invalid region coordinates
    print("\n2. Testing with invalid region...")
    # Create a test image first
    gen_result = service.generate_qr_code("Test", "error_test.png")
    if gen_result["success"]:
        region_result = service.decode_region("error_test.png", -10, -10, 50, 50)
        print(f"Result: success={region_result['success']}")
    
    # 3. File validation
    print("\n3. Testing file validation...")
    valid = service.validate_image_file("error_test.png")
    invalid = service.validate_image_file("non_existent.png")
    print(f"Valid file check: {valid}")
    print(f"Invalid file check: {invalid}")


def example_as_module():
    """Example of using service as a module in other applications"""
    print("\n=== Using as Module in Applications ===\n")
    
    class MyApplication:
        def __init__(self):
            # Initialize QR service as part of application
            self.qr_service = create_qr_service(log_level="WARNING")
            print("Application initialized with QR service")
        
        def create_user_qr(self, user_id: str, user_name: str) -> str:
            """Create QR code for user"""
            user_data = f"USER:{user_id}:{user_name}"
            output_file = f"user_{user_id}_qr.png"
            
            result = self.qr_service.generate_qr_code(user_data, output_file)
            
            if result["success"]:
                return output_file
            else:
                raise Exception(f"Failed to create user QR: {result.get('error')}")
        
        def scan_document(self, document_image: str) -> list:
            """Scan document for QR codes"""
            # Use grid scanning for thorough detection
            result = self.qr_service.decode_with_grid_scan(
                document_image, 
                grid_cols=3, grid_rows=3,
                mode="all"
            )
            
            all_codes = []
            if result["success"]:
                for region_result in result["results"]:
                    if region_result["result"]["success"]:
                        codes = region_result["result"].get("detected_codes", {})
                        for engine, detected in codes.items():
                            if detected:
                                all_codes.extend(detected)
            
            return all_codes
    
    # Use the application
    app = MyApplication()
    
    try:
        # Create QR for user
        qr_file = app.create_user_qr("12345", "John Doe")
        print(f"✅ Created user QR: {qr_file}")
        
        # Scan the created QR
        codes = app.scan_document(qr_file)
        print(f"✅ Scanned codes: {codes}")
        
    except Exception as e:
        print(f"❌ Application error: {e}")


if __name__ == "__main__":
    """Run all examples"""
    try:
        example_basic_usage()
        example_batch_operations()
        example_region_detection()
        example_service_configuration()
        example_error_handling()
        example_as_module()
        
        print("\n" + "="*50)
        print("✅ All examples completed successfully!")
        print("You can now use QRCodeService in your applications")
        
    except Exception as e:
        print(f"\n❌ Example failed: {e}")
        import traceback
        traceback.print_exc()
