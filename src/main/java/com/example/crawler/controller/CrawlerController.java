package com.example.crawler.controller;

import com.example.crawler.generator.ModelGenerator;
import com.example.crawler.service.CrawlerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping("/api/crawler")
public class CrawlerController {

    @Autowired
    private CrawlerService crawlerService;

    @PostMapping("/crawl")
    public Map<String,Object> crawl(@RequestBody Map<String,String> cfg) throws Exception {
        String jdbcUrl = cfg.get("jdbcUrl");
        String username = cfg.get("username");
        String password = cfg.get("password");
        return crawlerService.crawlDatabase(jdbcUrl, username, password);
    }

    @PostMapping("/generate")
    public String generateModels(@RequestBody Map<String,String> cfg) throws Exception {
        String jdbcUrl = cfg.get("jdbcUrl");
        String username = cfg.get("username");
        String password = cfg.get("password");
        String packageName = cfg.getOrDefault("packageName", "com.example.generated");
        String out = cfg.getOrDefault("outputDir", "generated-models");

        Map<String,Object> meta = crawlerService.crawlDatabase(jdbcUrl, username, password);
        Path outputPath = Paths.get(out, "src/main/java");

        for (String table : meta.keySet()) {
            Map<String,Object> tableInfo = (Map<String,Object>) meta.get(table);
            java.util.List<Map<String,Object>> cols = (java.util.List<Map<String,Object>>) tableInfo.get("columns");
            String className = capitalize(table);
            ModelGenerator.generatePojo(packageName, className, cols, outputPath);
        }

        return "Models generated to: " + outputPath.toAbsolutePath();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
