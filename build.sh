#!/bin/bash
# Install Java 17
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 17.0.7-tem
sdk use java 17.0.7-tem

# Install Maven
sdk install maven

# Build the application
mvn clean package -DskipTests

# Create output directory
mkdir -p dist

# Copy static files
cp -r src/main/resources/static/* dist/

# Copy the JAR file
cp target/alumni-network-1.0.0.jar dist/

echo "Build completed successfully"