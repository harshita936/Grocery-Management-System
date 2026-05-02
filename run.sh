#!/bin/bash
echo "========================================"
echo "  GroceryPro - Build and Run Script"
echo "========================================"

# Create output folders
mkdir -p out data

# Compile all Java files
echo "Compiling..."
javac -d out -sourcepath src src/grocery/*.java

if [ $? -ne 0 ]; then
    echo ""
    echo "COMPILE ERROR! Make sure Java JDK is installed."
    echo "Install with: sudo apt install default-jdk"
    exit 1
fi

echo "Compile successful!"
echo "Starting GroceryPro..."
echo ""

# Run the application
java -cp out grocery.Main
