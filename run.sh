#!/bin/bash

# LAN File Transfer Application Launcher
# Simple script to build and run the application

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Paths
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
JAR_FILE="$SCRIPT_DIR/target/FileTransfer-1.0-SNAPSHOT.jar"

echo -e "${BLUE}╔════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   LAN File Transfer Application        ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════╝${NC}"
echo ""

# Check Java installation
echo -e "${YELLOW}Checking Java installation...${NC}"
if ! command -v java &> /dev/null; then
    echo -e "${RED}❌ Java is not installed!${NC}"
    echo -e "${YELLOW}Please install Java 21 or later${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | grep -oP '(?<=")\d+(?:\.\d+)*' | head -1)
echo -e "${GREEN}✓ Java $JAVA_VERSION found${NC}"

# Check if JAR exists, if not build it
if [ ! -f "$JAR_FILE" ]; then
    echo ""
    echo -e "${YELLOW}Building application...${NC}"

    # Check Maven
    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}❌ Maven is not installed!${NC}"
        echo -e "${YELLOW}Please install Maven 3.6 or later${NC}"
        exit 1
    fi

    cd "$SCRIPT_DIR"
    mvn clean package -q -DskipTests
    echo -e "${GREEN}✓ Build completed${NC}"
else
    echo -e "${GREEN}✓ Application already built${NC}"
fi

echo ""
echo -e "${YELLOW}Starting application...${NC}"
echo ""

# Run the application
cd "$SCRIPT_DIR"

# Allow port as parameter
PORT=${1:-8080}

if [ "$PORT" != "8080" ]; then
    echo -e "${BLUE}Using custom port: $PORT${NC}"
    java -jar "$JAR_FILE" --server.port="$PORT"
else
    java -jar "$JAR_FILE"
fi
