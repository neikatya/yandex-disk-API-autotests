package com.example.api.utils;

import com.example.api.config.LocalConfig;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class to create public resources and get their keys
 * Run this once to setup public resources for tests
 *
 * Usage:
 * mvn test -Dtest="PublicResourcesSetup"
 */
public class PublicResourcesSetup {

    private static final Logger logger = LoggerFactory.getLogger(PublicResourcesSetup.class);

    @Test
    void setupPublicResources() {
        logger.info("Starting public resources setup...");
        logger.info("Base URL: {}", LocalConfig.getBaseUrl());

        // Ensure test root exists
        TestDataManager.ensureTestRootExists();

        // Create public resources
        TestDataManager.setupPublicResources();

        logger.info("Setup completed! Copy the keys above to your local.properties file.");
    }

    @Test
    void createPublicFileOnly() {
        logger.info("Creating public file...");
        TestDataManager.ensureTestRootExists();

        String publicKey = TestDataManager.createPublicFile("test_public_file.txt");

        if (publicKey != null) {
            logger.info("");
            logger.info("=== Add to local.properties ===");
            logger.info("valid_public_key={}", publicKey);
            logger.info("valid_public_file_key={}", publicKey);
            logger.info("================================");
        }
    }

    @Test
    void createPublicFolderOnly() {
        logger.info("Creating public folder...");
        TestDataManager.ensureTestRootExists();

        String publicKey = TestDataManager.createPublicFolder("test_public_folder");

        if (publicKey != null) {
            logger.info("");
            logger.info("=== Add to local.properties ===");
            logger.info("valid_public_folder_key={}", publicKey);
            logger.info("================================");
        }
    }
}
