# .PHONY: build run test clean all

# # Download JavaFX SDK if needed
# javafx-sdk:
#     curl -L "https://download2.gluonhq.com/openjfx/17.0.1/openjfx-17.0.1_osx-x64_bin-sdk.zip" -o javafx-sdk.zip
#     unzip -o javafx-sdk.zip
#     rm javafx-sdk.zip

# # Build with JavaFX
# build: javafx-sdk
#     export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
#     mvn clean package

# # Run tests with JavaFX
# test: javafx-sdk
#     export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
#     mvn test -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw

# # Run the application
# run: javafx-sdk
#     export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
#     java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -jar target/courier-app-1.0-SNAPSHOT.jar

# # Clean the build artifacts
# clean:
#     mvn clean

# # Build and run
# all: build run

.PHONY: build run test clean all

# Java source and build directories
SRC_DIR = src/main/java/com/labpro/model
BUILD_DIR = build
MAIN_CLASS = com.labpro.model.Main

# Build Java classes
build:
	@echo "Compiling Java classes..."
	@mkdir -p $(BUILD_DIR)
	javac -d $(BUILD_DIR) $(SRC_DIR)/*.java

# Run the main application
run: build
	@echo "Running application..."
	cd $(BUILD_DIR) && java $(MAIN_CLASS)

# Test individual classes (compile and run basic tests)
test: build
	@echo "Running basic tests..."
	cd $(BUILD_DIR) && java $(MAIN_CLASS)

# Test specific class (usage: make test-class CLASS=Status)
test-class: build
	@echo "Testing $(CLASS) class..."
	cd $(BUILD_DIR) && java com.labpro.model.$(CLASS)

# Clean build artifacts
clean:
	@echo "Cleaning build directory..."
	@rm -rf $(BUILD_DIR)
	@rm -f $(SRC_DIR)/*.class

# Quick compile in source directory
quick-build:
	@echo "Quick compilation in source directory..."
	cd $(SRC_DIR) && javac *.java

# Quick run from source directory
quick-run: quick-build
	@echo "Quick run from source directory..."
	cd $(SRC_DIR) && java Main

# Build and run
all: build run

# Debug build with assertions enabled
debug: build
	@echo "Running with assertions enabled..."
	cd $(BUILD_DIR) && java -ea $(MAIN_CLASS)

# List compiled classes
list:
	@echo "Compiled classes:"
	@find $(BUILD_DIR) -name "*.class" -type f 2>/dev/null || echo "No compiled classes found"
