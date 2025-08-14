#!/bin/bash
# Build script for QR Code Vision JAR

echo "Building QR Code Vision JAR..."
echo

# Clean and package
echo "Step 1: Cleaning previous build..."
./mvnw clean

echo
echo "Step 2: Packaging JAR with dependencies..."
./mvnw package -DskipTests

echo
echo "Step 3: Copying JAR to root directory..."
if [ -f "target/vision-0.0.1-SNAPSHOT.jar" ]; then
    cp "target/vision-0.0.1-SNAPSHOT.jar" "vision.jar"
    echo "✅ JAR copied to vision.jar"
else
    echo "❌ JAR file not found in target directory"
    exit 1
fi

echo
echo "Step 4: Testing JAR..."
java -jar vision.jar help

echo
echo "✅ Build completed successfully!"
echo
echo "Usage:"
echo "  java -jar vision.jar help                           - Show help"
echo "  java -jar vision.jar generate \"text\" output.png     - Generate QR code"
echo "  java -jar vision.jar decode image.png               - Decode QR/barcode"
echo "  java -jar vision.jar server                         - Start web server"
echo
echo "Python wrapper:"
echo "  python qr_tool.py --help                           - Show Python help"
echo "  python qr_tool.py generate \"text\" output.png       - Generate via Python"
echo "  python qr_tool.py decode image.png                 - Decode via Python"
echo "  python qr_tool.py example                          - Run examples"
