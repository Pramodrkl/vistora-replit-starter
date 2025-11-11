# Vistora Crawler - Replit Starter

## Quick start

1. Download this ZIP and go to Replit -> Create -> Import code or design -> Upload ZIP.
2. Once imported, open the Shell (Console) and run:
   ```
   mvn clean package -DskipTests
   mvn spring-boot:run
   ```
3. Use the provided Replit URL and call:
   - POST /api/crawler/crawl
   - POST /api/crawler/generate

This starter uses SQLite (file `sample.db`) so you can run everything inside Replit without external DB.
