package base;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TestData {

    private static final String FILE_NAME = "testdata.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = TestData.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (in == null) {
                throw new IllegalStateException(FILE_NAME + " not found on classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + FILE_NAME, e);
        }
    }

    private TestData() {
    }

    /** Required value: throws if the key is missing or blank. */
    public static String get(String key) {
        String value = getOptional(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing test data key: " + key);
        }
        return value;
    }

    /** Optional value: returns null if the key is missing or blank. */
    public static String getOptional(String key) {
        // A -D system property overrides the file (e.g. -Dchromedriver.path=...)
        String value = System.getProperty(key, PROPS.getProperty(key));
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}