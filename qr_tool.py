#!/usr/bin/env python3
"""
Python wrapper for QR Code & Barcode JAR Tool
Provides easy-to-use Python interface for QR code generation and decoding
Automatically detects and uses JDK 17+ for running the JAR
"""

import subprocess
import json
import os
import sys
from typing import Dict, List, Optional, Union
import argparse
import platform


def find_java_executable():
    """
    Find the best Java executable to use
    Priority:
    1. JDK 17+ from known paths
    2. JAVA_HOME environment variable
    3. System PATH java
    """
    
    # Known JDK installation paths
    if platform.system() == "Windows":
        jdk_paths = [
            r"C:\DevTools\Java\jdk-17_windows-x64_bin\bin\java.exe",
            r"C:\Program Files\Java\jdk-17\bin\java.exe",
            r"C:\Program Files\Java\jdk-21\bin\java.exe",
            r"C:\Program Files\Java\jdk-19\bin\java.exe",
            r"C:\Program Files\Java\jdk-18\bin\java.exe",
            r"C:\Program Files\Oracle\Java\jdk-17\bin\java.exe",
            r"C:\Program Files (x86)\Java\jdk-17\bin\java.exe",
        ]
    else:
        jdk_paths = [
            "/usr/lib/jvm/java-17-openjdk/bin/java",
            "/usr/lib/jvm/java-21-openjdk/bin/java",
            "/usr/lib/jvm/java-19-openjdk/bin/java",
            "/usr/lib/jvm/java-18-openjdk/bin/java",
            "/opt/java/jdk-17/bin/java",
            "/opt/java/jdk-21/bin/java",
        ]
    
    # 1. Try known JDK paths
    for java_path in jdk_paths:
        if os.path.exists(java_path):
            version = get_java_version(java_path)
            if version and version >= 17:
                print(f"✅ Found JDK {version} at: {java_path}")
                return java_path
    
    # 2. Try JAVA_HOME
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        java_path = os.path.join(java_home, "bin", "java.exe" if platform.system() == "Windows" else "java")
        if os.path.exists(java_path):
            version = get_java_version(java_path)
            if version and version >= 17:
                print(f"✅ Found JDK {version} from JAVA_HOME: {java_path}")
                return java_path
    
    # 3. Try system PATH
    try:
        java_path = "java"
        version = get_java_version(java_path)
        if version and version >= 17:
            print(f"✅ Found JDK {version} from PATH")
            return java_path
    except:
        pass
    
    # If no suitable Java found, show error and suggestions
    print("❌ No suitable Java installation found!")
    print("Requirements: Java 17 or higher")
    print("\nSuggestions:")
    print("1. Install JDK 17+ and set JAVA_HOME environment variable")
    print("2. Add JDK 17+ bin directory to PATH")
    print("3. Install JDK 17+ to one of these paths:")
    for path in jdk_paths[:3]:
        print(f"   - {path}")
    
    return None


def get_java_version(java_executable):
    """Get Java version number"""
    try:
        result = subprocess.run(
            [java_executable, "-version"],
            capture_output=True,
            text=True,
            timeout=10
        )
        
        # Parse version from output
        version_line = result.stderr.split('\n')[0] if result.stderr else ""
        if "version" in version_line:
            # Extract version number (e.g., "17.0.1" from 'openjdk version "17.0.1"')
            import re
            match = re.search(r'"(\d+)\.(\d+)\.(\d+)', version_line)
            if match:
                major = int(match.group(1))
                return major
            # Try alternative format
            match = re.search(r'"(\d+)"', version_line)
            if match:
                return int(match.group(1))
                
    except Exception as e:
        pass
    
    return None


class QRCodeTool:
    """Python wrapper for QR Code & Barcode JAR Tool with automatic JDK detection"""
    
    def __init__(self, jar_path: str = "vision.jar"):
        """
        Initialize QR Code Tool with automatic Java detection
        
        Args:
            jar_path: Path to the JAR file
        """
        self.jar_path = jar_path
        if not os.path.exists(jar_path):
            raise FileNotFoundError(f"JAR file not found: {jar_path}")
        
        # Find suitable Java executable
        self.java_executable = find_java_executable()
        if not self.java_executable:
            raise RuntimeError("No suitable Java installation found. Please install JDK 17+")
    
    def _run_command(self, command: List[str]) -> Dict:
        """
        Run JAR command and return JSON result
        
        Args:
            command: Command arguments to pass to JAR
            
        Returns:
            Dictionary containing the result
        """
        try:
            full_command = [self.java_executable, "-jar", self.jar_path] + command
            print(f"🚀 Running: {' '.join(full_command[:4])} ...")
            
            # Use UTF-8 encoding to handle Unicode properly  
            result = subprocess.run(
                full_command,
                capture_output=True,
                text=True,
                encoding='utf-8',
                errors='replace',  # Replace invalid chars instead of failing
                timeout=30  # 30 second timeout
            )
            
            if result.returncode != 0:
                return {
                    "success": False,
                    "error": f"Command failed with exit code {result.returncode}",
                    "stderr": result.stderr,
                    "stdout": result.stdout
                }
            
            # Try to parse JSON output (should be the last line)
            output_lines = result.stdout.strip().split('\n')
            json_line = None
            
            # Look for JSON in the output (starts with { or [)
            for line in reversed(output_lines):
                line = line.strip()
                if line.startswith('{') or line.startswith('['):
                    json_line = line
                    break
            
            if json_line:
                try:
                    return json.loads(json_line)
                except json.JSONDecodeError as e:
                    return {
                        "success": False,
                        "error": f"Failed to parse JSON output: {e}",
                        "raw_output": result.stdout,
                        "stderr": result.stderr
                    }
            else:
                return {
                    "success": False,
                    "error": "No JSON output found",
                    "raw_output": result.stdout,
                    "stderr": result.stderr
                }
                
        except subprocess.TimeoutExpired:
            return {
                "success": False,
                "error": "Command timed out after 30 seconds"
            }
        except Exception as e:
            return {
                "success": False,
                "error": f"Unexpected error: {e}"
            }
    
    def generate_qr_code(self, text: str, output_file: str, 
                        width: int = 300, height: int = 300, 
                        format: str = "PNG") -> Dict:
        """
        Generate QR code from text
        
        Args:
            text: Text to encode in QR code
            output_file: Output file path
            width: Image width (default: 300)
            height: Image height (default: 300)
            format: Image format - PNG or JPG (default: PNG)
            
        Returns:
            Dictionary containing the result
        """
        command = [
            "generate", 
            text, 
            output_file, 
            str(width), 
            str(height), 
            format
        ]
        return self._run_command(command)
    
    def decode_image(self, image_file: str, mode: str = "all") -> Dict:
        """
        Decode QR code/barcode from image
        
        Args:
            image_file: Path to image file
            mode: Decoding mode - "all", "qr", "qr-zxing", "qr-boofcv", "barcode"
            
        Returns:
            Dictionary containing the decoded results
        """
        if not os.path.exists(image_file):
            return {
                "success": False,
                "error": f"Image file not found: {image_file}"
            }
        
        command = ["decode", image_file, mode]
        return self._run_command(command)
    
    def decode_qr_code(self, image_file: str, engine: str = "zxing") -> Dict:
        """
        Decode QR code specifically
        
        Args:
            image_file: Path to image file
            engine: QR decoding engine - "zxing" or "boofcv"
            
        Returns:
            Dictionary containing the decoded QR code
        """
        mode = f"qr-{engine}"
        return self.decode_image(image_file, mode)
    
    def decode_barcode(self, image_file: str) -> Dict:
        """
        Decode barcode from image
        
        Args:
            image_file: Path to image file
            
        Returns:
            Dictionary containing the decoded barcode
        """
        return self.decode_image(image_file, "barcode")
    
    def decode_region(self, image_file: str, x: int, y: int, width: int, height: int, mode: str = "all") -> Dict:
        """
        Decode QR code/barcode from specific region
        
        Args:
            image_file: Path to image file
            x: X coordinate of top-left corner
            y: Y coordinate of top-left corner
            width: Width of region
            height: Height of region
            mode: Decoding mode - "all", "qr", "qr-zxing", "qr-boofcv", "barcode"
            
        Returns:
            Dictionary containing the decode results from region
        """
        if not os.path.exists(image_file):
            return {
                "success": False,
                "error": f"Image file not found: {image_file}"
            }
        
        command = ["decode-region", image_file, str(x), str(y), str(width), str(height), mode]
        return self._run_command(command)


def main():
    """Command line interface"""
    parser = argparse.ArgumentParser(description="QR Code & Barcode Tool Python Wrapper")
    parser.add_argument("--jar", default="vision.jar", help="Path to JAR file")
    
    subparsers = parser.add_subparsers(dest="command", help="Available commands")
    
    # Generate command
    gen_parser = subparsers.add_parser("generate", help="Generate QR code")
    gen_parser.add_argument("text", help="Text to encode")
    gen_parser.add_argument("output", help="Output file path")
    gen_parser.add_argument("--width", type=int, default=300, help="Image width")
    gen_parser.add_argument("--height", type=int, default=300, help="Image height")
    gen_parser.add_argument("--format", default="PNG", choices=["PNG", "JPG"], 
                           help="Image format")
    
    # Decode command
    dec_parser = subparsers.add_parser("decode", help="Decode QR code/barcode")
    dec_parser.add_argument("image", help="Image file path")
    dec_parser.add_argument("--mode", default="all", 
                           choices=["all", "qr", "qr-zxing", "qr-boofcv", "barcode"],
                           help="Decoding mode")
    
    # Region decode command
    region_parser = subparsers.add_parser("region", help="Decode QR code/barcode from region")
    region_parser.add_argument("image", help="Image file path")
    region_parser.add_argument("x", type=int, help="X coordinate of top-left corner")
    region_parser.add_argument("y", type=int, help="Y coordinate of top-left corner")
    region_parser.add_argument("width", type=int, help="Width of region")
    region_parser.add_argument("height", type=int, help="Height of region")
    region_parser.add_argument("--mode", default="all", 
                              choices=["all", "qr", "qr-zxing", "qr-boofcv", "barcode"],
                              help="Decoding mode")
    
    # Example command
    example_parser = subparsers.add_parser("example", help="Run examples")
    
    args = parser.parse_args()
    
    if not args.command:
        parser.print_help()
        return
    
    try:
        tool = QRCodeTool(args.jar)
        
        if args.command == "generate":
            result = tool.generate_qr_code(
                args.text, args.output, args.width, args.height, args.format
            )
            print(json.dumps(result, indent=2))
            
        elif args.command == "decode":
            result = tool.decode_image(args.image, args.mode)
            print(json.dumps(result, indent=2))
            
        elif args.command == "region":
            result = tool.decode_region(
                args.image, args.x, args.y, args.width, args.height, args.mode
            )
            print(json.dumps(result, indent=2))
            
        elif args.command == "example":
            run_examples(tool)
            
    except Exception as e:
        print(f"Error: {e}", file=sys.stderr)
        sys.exit(1)


def run_examples(tool: QRCodeTool):
    """Run example operations"""
    print("=== QR Code Tool Examples ===\n")
    
    # Example 1: Generate QR code
    print("1. Generating QR code...")
    result = tool.generate_qr_code(
        "https://github.com/spring-projects/spring-boot",
        "example_qr.png",
        400, 400, "PNG"
    )
    print(f"Generate result: {json.dumps(result, indent=2)}")
    
    if result.get("success"):
        print("✅ QR code generated successfully!")
        
        # Example 2: Decode the generated QR code
        print("\n2. Decoding the generated QR code...")
        decode_result = tool.decode_image("example_qr.png", "all")
        print(f"Decode result: {json.dumps(decode_result, indent=2)}")
        
        if decode_result.get("success"):
            detected_codes = decode_result.get("detected_codes", {})
            if detected_codes:
                print("✅ QR code decoded successfully!")
                for code_type, codes in detected_codes.items():
                    print(f"  {code_type}: {codes}")
            else:
                print("⚠️ No codes detected")
    else:
        print("❌ Failed to generate QR code")
    
    # Example 3: Different QR code types
    print("\n3. Generating different types of QR codes...")
    
    examples = [
        ("mailto:test@example.com?subject=Hello", "qr_email.png"),
        ("tel:+84123456789", "qr_phone.png"),
        ("Xin chào! QR code tiếng Việt", "qr_vietnamese.png"),
        ("WIFI:T:WPA;S:MyNetwork;P:MyPassword;;", "qr_wifi.png")
    ]
    
    for text, filename in examples:
        result = tool.generate_qr_code(text, filename, 300, 300, "PNG")
        status = "✅" if result.get("success") else "❌"
        print(f"  {status} {filename}: {text[:30]}...")


if __name__ == "__main__":
    main()
