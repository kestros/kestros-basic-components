package io.kestros.cms.components.basic.core.structure;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.io.IOUtils;
import org.junit.Test;

/**
 * What the shipped containers let an author add (#2421, D-CMS-103, D-CMS-104, D-CMS-151): no
 * navigation inside a Container, Section or Accordion Panel, no table inside a Table Cell, and no
 * Add Component on a Grid, whose columns hold its components.
 */
public class ContainerAllowedComponentsTest {

  private static final String COMPONENTS = "/libs/kestros/commons/components/";

  private static String read(String file) throws IOException {
    String path = COMPONENTS + file + ".json";
    try (InputStream in = ContainerAllowedComponentsTest.class.getResourceAsStream(path)) {
      assertNotNull(path, in);
      return IOUtils.toString(in, StandardCharsets.UTF_8);
    }
  }

  private static List<String> allowedComponents(String file) throws IOException {
    Matcher list = Pattern.compile("\"kes:allowedComponents\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(
            read(file));
    assertTrue(file + " has no kes:allowedComponents", list.find());
    List<String> values = new ArrayList<>();
    Matcher value = Pattern.compile("\"([^\"]*)\"").matcher(list.group(1));
    while (value.find()) {
      values.add(value.group(1));
    }
    return values;
  }

  @Test
  public void testContainerDoesNotAllowNavigationComponents() throws IOException {
    assertEquals(Arrays.asList("!group:.hidden", "!group:Navigation Components", "*"),
            allowedComponents("structure/container"));
  }

  @Test
  public void testSectionDoesNotAllowNavigationComponents() throws IOException {
    assertEquals(Arrays.asList("!group:.hidden", "!group:Navigation Components", "*"),
            allowedComponents("structure/section"));
  }

  @Test
  public void testAccordionPanelDoesNotAllowNavigationComponents() throws IOException {
    assertEquals(Arrays.asList("!group:.hidden", "!group:Navigation Components",
            "!*accordion-panel*", "*"), allowedComponents("structure/accordion-panel"));
  }

  @Test
  public void testExcludedGroupIsTheGroupTheNavigationComponentsAreIn() throws IOException {
    for (String component : Arrays.asList("breadcrumbs", "navigation", "top-navigation")) {
      assertTrue(component, read("navigation/" + component).contains(
              "\"componentGroup\": \"Navigation Components\""));
    }
  }

  @Test
  public void testTableCellAllowsContentComponentsExceptTable() throws IOException {
    assertEquals(Arrays.asList("!*content/table", "group:Content Components"),
            allowedComponents("content/table-cell"));
  }

  @Test
  public void testGridHasNoCreateDialog() throws IOException {
    assertFalse(read("structure/grid/datasources/default").contains("\"create\""));
  }
}
