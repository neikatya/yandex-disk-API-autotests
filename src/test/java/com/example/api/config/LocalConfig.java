package com.example.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class LocalConfig {

    private static final Properties properties = new Properties();
    private static final String LOCAL_PROPERTIES = "local.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = LocalConfig.class.getClassLoader()
                .getResourceAsStream(LOCAL_PROPERTIES)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Failed to load " + LOCAL_PROPERTIES + ": " + e.getMessage());
        }
    }

    private static String getConfigValue(String sysProp, String envVar, String propKey, String defaultValue) {
        String value = System.getProperty(sysProp);
        if (value == null || value.isEmpty()) {
            value = System.getenv(envVar);
        }
        if (value == null || value.isEmpty()) {
            value = properties.getProperty(propKey);
        }
        if (value == null || value.isEmpty()) {
            value = defaultValue;
        }
        return value;
    }

    public static String getBaseUrl() {
        return getConfigValue("baseUrl", "BASE_URL", "base_url", "https://cloud-api.yandex.net");
    }

    public static String getOAuthTokenValid() {
        return getConfigValue("oauthTokenValid", "OAUTH_TOKEN_VALID", "oauth_token_valid", null);
    }

    public static String getOAuthTokenInvalid() {
        return getConfigValue("oauthTokenInvalid", "OAUTH_TOKEN_INVALID", "oauth_token_invalid", "invalid_token_12345");
    }

    public static String getOAuthTokenInsufficientScope() {
        return getConfigValue("oauthTokenInsufficientScope", "OAUTH_TOKEN_INSUFFICIENT_SCOPE", "oauth_token_insufficient_scope", null);
    }

    public static String getExistingResourcePath() {
        return getConfigValue("existingResourcePath", "EXISTING_RESOURCE_PATH", "existing_resource_path", null);
    }

    public static String getNonExistingResourcePath() {
        return getConfigValue("nonExistingResourcePath", "NON_EXISTING_RESOURCE_PATH", "non_existing_resource_path", "/path/to/non_existing_resource_" + System.currentTimeMillis());
    }

    public static String getExistingFolderPath() {
        return getConfigValue("existingFolderPath", "EXISTING_FOLDER_PATH", "existing_folder_path", null);
    }

    public static String getExistingOperationId() {
        return getConfigValue("existingOperationId", "EXISTING_OPERATION_ID", "existing_operation_id", null);
    }

    public static String getValidOperationId() {
        return getConfigValue("validOperationId", "VALID_OPERATION_ID", "valid_operation_id", null);
    }

    public static String getInProgressOperationId() {
        return getConfigValue("inProgressOperationId", "IN_PROGRESS_OPERATION_ID", "in_progress_operation_id", null);
    }

    public static String getFailedOperationId() {
        return getConfigValue("failedOperationId", "FAILED_OPERATION_ID", "failed_operation_id", null);
    }

    public static String getTestRootPath() {
        return getConfigValue("testRootPath", "TEST_ROOT_PATH", "test_root_path", "/autotest");
    }

    public static boolean isCleanupEnabled() {
        String value = getConfigValue("cleanupEnabled", "CLEANUP_ENABLED", "cleanup_enabled", "true");
        return Boolean.parseBoolean(value);
    }

    public static String getValidUrlForUpload() {
        return getConfigValue("validUrlForUpload", "VALID_URL_FOR_UPLOAD", "valid_url_for_upload", "https://example.com/sample.txt");
    }

    public static int getTimeout() {
        String value = getConfigValue("timeout", "TIMEOUT", "request.timeout", "30");
        return Integer.parseInt(value);
    }
}
