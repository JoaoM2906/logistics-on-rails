package warehouse.Tree;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;

public final class TestResources {

  private TestResources() {}

  public static String resourcePath(String resourceName) {
    ClassLoader cl = TestResources.class.getClassLoader();
    URL url = cl.getResource(resourceName);

    if (url == null) {
      throw new IllegalStateException("Resource not found: " + resourceName);
    }

    try {
      return Paths.get(url.toURI()).toString();
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Invalid URI for resource " + resourceName, e);
    }
  }
}
