package io.kestros.cms.components.basic.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/**
 * The Configure window only opens for a configure.json written for the current dialog
 * (kestros/cms2/dialog). One still on the old kestros/cms/dialog answers with an error (#2803).
 */
public class ConfigureDialogsTest {

  private static final String COMPONENTS = "/libs/kestros/commons/components";

  private static final String[] ALLOWED_COMPONENT_DIALOGS = {"structure/container",
          "structure/section", "content/button-group"};

  private static final Pattern RESOURCE_TYPE = Pattern.compile(
          "\"sling:resourceType\"\\s*:\\s*\"([^\"]*)\"");

  private static Path componentsRoot() throws URISyntaxException {
    URL url = ConfigureDialogsTest.class.getResource(COMPONENTS);
    assertNotNull(COMPONENTS, url);
    return Paths.get(url.toURI());
  }

  private static String read(Path file) throws IOException {
    return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
  }

  @Test
  public void testEveryConfigureDialogUsesTheCurrentWindow() throws Exception {
    List<Path> dialogs;
    try (Stream<Path> files = Files.walk(componentsRoot())) {
      dialogs = files.filter(file -> file.endsWith("configure.json")).collect(Collectors.toList());
    }
    assertTrue("configure.json files found: " + dialogs,
            dialogs.size() >= ALLOWED_COMPONENT_DIALOGS.length);
    for (Path dialog : dialogs) {
      Matcher types = RESOURCE_TYPE.matcher(read(dialog));
      assertTrue(dialog + " has a sling:resourceType", types.find());
      assertEquals(dialog.toString(), "kestros/cms2/dialog", types.group(1));
      while (types.find()) {
        assertFalse(dialog + " uses the old " + types.group(1),
                types.group(1).startsWith("kestros/cms/"));
      }
    }
  }

  @Test
  public void testAllowedComponentFieldSavesToAllowedComponents() throws Exception {
    Pattern field = Pattern.compile("\\{[^{}]*\"kestros/cms2/fields/general/textfield\"[^{}]*}");
    for (String component : ALLOWED_COMPONENT_DIALOGS) {
      Matcher matcher = field.matcher(
              read(componentsRoot().resolve(component).resolve("configure.json")));
      assertTrue(component + " has a text field", matcher.find());
      String properties = matcher.group().replaceAll("\"\\s*:\\s*\"", "\":\"");
      assertTrue(component, properties.contains("\"label\":\"Allowed Component\""));
      assertTrue(component, properties.contains("\"name\":\"kes:allowedComponents\""));
    }
  }
}
