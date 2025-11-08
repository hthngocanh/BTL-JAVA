#!/bin/bash

# Xóa thư mục bin cũ và tạo mới
rm -rf bin/*

# Compile tất cả file .java
echo "🔨 Đang compile..."
javac -d bin -cp "lib/*:src" src/**/*.java

if [ $? -eq 0 ]; then
    echo "✅ Compile thành công!"
    echo "📦 File .class đã được lưu vào folder bin/"
else
    echo "❌ Compile thất bại!"
    exit 1
fi
