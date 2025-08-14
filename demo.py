#!/usr/bin/env python3
"""
Demo script for QR Code Tool
Quick testing and demonstration with automatic JDK detection
"""

import os
import sys
import json
from qr_tool import QRCodeTool, find_java_executable


def main():
    """Run demo operations"""
    
    # Check Java installation first
    print("🔍 Checking Java installation...")
    java_exec = find_java_executable()
    if not java_exec:
        print("❌ Cannot proceed without Java 17+")
        sys.exit(1)
    
    # Check if JAR file exists
    jar_file = "vision.jar"
    if not os.path.exists(jar_file):
        print("❌ JAR file not found!")
        print("Please run build.bat (Windows) or build.sh (Linux/macOS) first")
        print("Or build manually with: mvnw clean package -DskipTests")
        sys.exit(1)
    
    print("🚀 QR Code Tool Demo")
    print("=" * 50)
    
    try:
        tool = QRCodeTool(jar_file)
        print(f"☕ Using Java: {tool.java_executable}")
        
        # Demo 1: Generate simple QR code
        print("\n📝 Demo 1: Generate QR code")
        result = tool.generate_qr_code(
            "Hello from Python with JDK 17!", 
            "demo_qr.png", 
            300, 300, "PNG"
        )
        
        if result.get("success"):
            print("✅ QR code generated: demo_qr.png")
            
            # Demo 2: Decode the generated QR code
            print("\n🔍 Demo 2: Decode QR code")
            decode_result = tool.decode_image("demo_qr.png", "all")
            
            if decode_result.get("success"):
                detected = decode_result.get("detected_codes", {})
                if detected:
                    print("✅ QR code decoded successfully!")
                    for code_type, codes in detected.items():
                        print(f"  📱 {code_type}: {codes}")
                else:
                    print("⚠️ No codes detected")
            else:
                print(f"❌ Decode failed: {decode_result.get('error')}")
        else:
            print(f"❌ Generate failed: {result.get('error')}")
            if "stderr" in result:
                print(f"Error details: {result['stderr']}")
        
        # Demo 3: Generate different types
        print("\n🎯 Demo 3: Generate different QR types")
        
        examples = [
            ("https://github.com/spring-projects/spring-boot", "url_qr.png", "URL"),
            ("mailto:test@example.com?subject=Hello", "email_qr.png", "Email"),
            ("tel:+84123456789", "phone_qr.png", "Phone"),
            ("Xin chào! QR code tiếng Việt có dấu", "vietnamese_qr.png", "Vietnamese Text"),
        ]
        
        for text, filename, description in examples:
            result = tool.generate_qr_code(text, filename, 250, 250, "PNG")
            status = "✅" if result.get("success") else "❌"
            print(f"  {status} {description}: {filename}")
            if not result.get("success"):
                print(f"    Error: {result.get('error', 'Unknown error')}")
        
        # Demo 4: Test different decode modes
        if os.path.exists("demo_qr.png"):
            print("\n⚙️ Demo 4: Test different decode engines")
            
            # ZXing engine
            result = tool.decode_qr_code("demo_qr.png", "zxing")
            if result.get("success"):
                qr_content = result.get("qr_code", "")
                print(f"  📱 ZXing: {qr_content}")
            
            # BoofCV engine
            result = tool.decode_qr_code("demo_qr.png", "boofcv")
            if result.get("success"):
                qr_codes = result.get("qr_codes", [])
                print(f"  📱 BoofCV: {qr_codes}")
        
        print("\n🎉 Demo completed!")
        print("\nGenerated files:")
        
        demo_files = [
            "demo_qr.png", "url_qr.png", "email_qr.png", 
            "phone_qr.png", "vietnamese_qr.png"
        ]
        
        for filename in demo_files:
            if os.path.exists(filename):
                size = os.path.getsize(filename)
                print(f"  📄 {filename} ({size} bytes)")
        
        print(f"\n💡 Tips:")
        print(f"  - Run with JDK 17+: {java_exec} -jar {jar_file} server")
        print(f"  - Use 'python qr_tool.py --help' for more options")
        print(f"  - Check README.md for detailed usage")
        
    except Exception as e:
        print(f"❌ Error: {e}")
        if "Java" in str(e):
            print("\n🔧 Java troubleshooting:")
            print("1. Install JDK 17 or higher")
            print("2. Set JAVA_HOME environment variable")
            print("3. Add JDK bin directory to PATH")
        sys.exit(1)


if __name__ == "__main__":
    main()
