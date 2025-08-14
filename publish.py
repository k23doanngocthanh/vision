#!/usr/bin/env python3
"""
Build and publish script for QR Vision Service
"""

import os
import sys
import subprocess
import shutil
from pathlib import Path

def run_command(cmd, description):
    """Run command and check success"""
    print(f"🔧 {description}...")
    result = subprocess.run(cmd, shell=True, capture_output=True, text=True)
    
    if result.returncode != 0:
        print(f"❌ {description} failed:")
        print(result.stderr)
        return False
    
    print(f"✅ {description} completed")
    return True

def check_requirements():
    """Check if required tools are installed"""
    print("🔍 Checking requirements...")
    
    requirements = [
        ("python", "Python interpreter"),
        ("pip", "Python package installer"),
        ("twine", "PyPI upload tool (install with: pip install twine)")
    ]
    
    missing = []
    for cmd, desc in requirements:
        try:
            subprocess.run([cmd, "--version"], capture_output=True, check=True)
            print(f"  ✅ {desc}")
        except (subprocess.CalledProcessError, FileNotFoundError):
            print(f"  ❌ {desc}")
            missing.append(cmd)
    
    if missing:
        print(f"\n❌ Missing requirements: {', '.join(missing)}")
        if "twine" in missing:
            print("   Install with: pip install twine")
        return False
    
    return True

def prepare_package():
    """Prepare package for distribution"""
    print("📦 Preparing package...")
    
    # Ensure JAR file exists
    jar_source = "vision.jar"
    jar_target = "qr_vision_service/vision.jar"
    
    if not os.path.exists(jar_source):
        print(f"❌ JAR file not found: {jar_source}")
        print("   Build it first with: mvnw clean package")
        return False
    
    if not os.path.exists(jar_target):
        shutil.copy2(jar_source, jar_target)
        print(f"  ✅ Copied {jar_source} to {jar_target}")
    
    # Copy README for PyPI
    if os.path.exists("README_PYPI.md"):
        shutil.copy2("README_PYPI.md", "README.md")
        print("  ✅ Using PyPI README")
    
    return True

def build_package():
    """Build the package"""
    print("🏗️ Building package...")
    
    # Clean previous builds
    for dir_name in ["build", "dist", "qr_vision_service.egg-info"]:
        if os.path.exists(dir_name):
            shutil.rmtree(dir_name)
            print(f"  🧹 Cleaned {dir_name}")
    
    # Build package
    return run_command("python -m build", "Building wheel and source distribution")

def test_package():
    """Test the built package"""
    print("🧪 Testing package...")
    
    # Check if dist files exist
    dist_files = list(Path("dist").glob("*"))
    if not dist_files:
        print("❌ No distribution files found")
        return False
    
    print(f"  ✅ Found {len(dist_files)} distribution files:")
    for f in dist_files:
        print(f"    - {f.name}")
    
    # Test installation in temporary environment
    return run_command("python -m pip check", "Checking package consistency")

def upload_to_testpypi():
    """Upload to TestPyPI"""
    print("📤 Uploading to TestPyPI...")
    
    cmd = "python -m twine upload --repository testpypi dist/*"
    return run_command(cmd, "Uploading to TestPyPI")

def upload_to_pypi():
    """Upload to PyPI"""
    print("📤 Uploading to PyPI...")
    
    # Confirm upload
    response = input("🚨 This will upload to REAL PyPI. Continue? (yes/no): ")
    if response.lower() != "yes":
        print("❌ Upload cancelled")
        return False
    
    cmd = "python -m twine upload dist/*"
    return run_command(cmd, "Uploading to PyPI")

def main():
    """Main execution"""
    print("🚀 QR Vision Service - Build & Publish Tool")
    print("=" * 50)
    
    # Parse arguments
    import argparse
    parser = argparse.ArgumentParser(description="Build and publish QR Vision Service")
    parser.add_argument("--test", action="store_true", help="Upload to TestPyPI instead of PyPI")
    parser.add_argument("--build-only", action="store_true", help="Only build, don't upload")
    
    args = parser.parse_args()
    
    # Check requirements
    if not check_requirements():
        sys.exit(1)
    
    # Prepare package
    if not prepare_package():
        sys.exit(1)
    
    # Build package
    if not build_package():
        sys.exit(1)
    
    # Test package
    if not test_package():
        sys.exit(1)
    
    if args.build_only:
        print("\n🎉 Package built successfully!")
        print("📁 Distribution files in: dist/")
        return
    
    # Upload
    if args.test:
        success = upload_to_testpypi()
        if success:
            print("\n🎉 Package uploaded to TestPyPI!")
            print("📝 Test installation with:")
            print("   pip install --index-url https://test.pypi.org/simple/ qr-vision-service")
    else:
        success = upload_to_pypi()
        if success:
            print("\n🎉 Package uploaded to PyPI!")
            print("📝 Install with:")
            print("   pip install qr-vision-service")
    
    if not success:
        sys.exit(1)

if __name__ == "__main__":
    main()
