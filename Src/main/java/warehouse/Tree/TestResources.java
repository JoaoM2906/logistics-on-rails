package warehouse.Tree;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;

public final class TestResources {

  private TestResources() {}

  public static String resourcePath(String resourceName) {
    URL url = TestResources.class.getClassLoader().getResource(resourceName);
    assertNotNull(url, "Resource not found: " + resourceName);

    try {
      return Paths.get(url.toURI()).toString();
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Invalid URI for resource " + resourceName, e);
    }
  }
}
