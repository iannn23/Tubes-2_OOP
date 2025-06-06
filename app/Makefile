.PHONY: setup build run test clean all

# Versi dan URL JavaFX SDK
JAVAFX_VERSION = 21.0.2
JAVAFX_SDK_URL = https://download2.gluonhq.com/openjfx/$(JAVAFX_VERSION)/openjfx-$(JAVAFX_VERSION)_linux-x64_bin-sdk.zip
JAVAFX_SDK_DIR = javafx-sdk-$(JAVAFX_VERSION)

# Path untuk JavaFX SDK
export PATH_TO_FX := $(shell pwd)/$(JAVAFX_SDK_DIR)/lib

# Unduh dan ekstrak JavaFX SDK (jika belum ada)
setup:
	@if [ ! -d "$(JAVAFX_SDK_DIR)" ]; then \
		echo "Downloading JavaFX SDK..."; \
		curl -L "$(JAVAFX_SDK_URL)" -o javafx-sdk.zip; \
		unzip javafx-sdk.zip; \
		rm javafx-sdk.zip; \
	else \
		echo "JavaFX SDK already exists."; \
	fi

# Compile dan buat fat-jar dengan Maven
build: setup clean
	mvn clean compile assembly:single

# Jalankan aplikasi dari fat-jar
run: build
	@echo "Running the Courier App..."
	@PATH_TO_FX="$$PWD/javafx-sdk-$(JAVAFX_VERSION)/lib" && \
	java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
	     -jar target/courier-app-1.0-SNAPSHOT-jar-with-dependencies.jar

# Jalankan Unit Testing
test: setup
	mvn test -Djava.awt.headless=true -Dtestfx.robot=glass \
	-Dglass.platform=Monocle -Dmonocle.platform=Headless \
	-Dprism.order=sw

# Bersihkan hasil build
clean:
	@echo "Cleaning target folder contents..."
	@rm -rf target/* target/.* 2>/dev/null || true

# Compile dan jalankan aplikasi secara bersamaan
all: build run
