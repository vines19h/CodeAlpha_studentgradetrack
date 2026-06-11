#!/bin/bash
# ─────────────────────────────────────────────────────────────────────────────
# GradeTracker - Java Backend Runner
# Requirements: Java JDK 11+ must be installed (includes javac)
# ─────────────────────────────────────────────────────────────────────────────

set -e

JAVA_SRC="src/main/java/com/gradetracker"
OUT="out"

echo ""
echo "  ┌─────────────────────────────────┐"
echo "  │  📊  GradeTracker Backend       │"
echo "  └─────────────────────────────────┘"
echo ""

# Check for javac
if ! command -v javac &> /dev/null; then
    echo "❌ javac not found. Install JDK:"
    echo "   Ubuntu/Debian: sudo apt install default-jdk"
    echo "   macOS:         brew install openjdk"
    echo "   Windows:       https://adoptium.net"
    exit 1
fi

echo "☕ Java compiler: $(javac -version 2>&1)"
echo ""

# Compile
echo "🔨 Compiling Java sources…"
mkdir -p "$OUT"
javac -d "$OUT" "$JAVA_SRC"/*.java
echo "✅ Compiled successfully"
echo ""

# Run
echo "🚀 Starting server on http://localhost:8080"
echo "   Open webapp/index.html in your browser"
echo "   Press Ctrl+C to stop"
echo ""
java -cp "$OUT" com.gradetracker.Main
