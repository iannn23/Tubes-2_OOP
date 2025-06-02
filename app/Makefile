.PHONY: build run clean all

# ------------------------------------------------------------
# 1. Build: gunakan Maven untuk compile (mengambil dependency dari pom.xml)
# ------------------------------------------------------------
build:
	@echo "Building project with Maven..."
	mvn clean compile

# ------------------------------------------------------------
# 2. Run: gunakan Maven Exec Plugin untuk menjalankan Main
#    (pastikan pom.xml sudah memiliki konfigurasi exec-maven-plugin 
#     dengan mainClass = com.labpro.model.Main)
# ------------------------------------------------------------
run: build
	@echo "Running application via Maven..."
	mvn exec:java -Dexec.mainClass=com.labpro.model.Main

# ------------------------------------------------------------
# 3. Clean: bersihkan hasil build Maven
# ------------------------------------------------------------
clean:
	@echo "Cleaning project (Maven clean)..."
	mvn clean

# ------------------------------------------------------------
# 4. All: build lalu run
# ------------------------------------------------------------
all: build run
