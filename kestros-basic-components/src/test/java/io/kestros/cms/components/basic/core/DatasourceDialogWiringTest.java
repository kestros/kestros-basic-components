package io.kestros.cms.components.basic.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/**
 * #2754: the built-in datasource dialogs write the properties their models read. A dialog field
 * names its property with {@code name} or, in older dialogs, {@code propertyName}.
 */
public class DatasourceDialogWiringTest {

  private static final String COMPONENTS = "/libs/kestros/commons/components";

  private static final ObjectMapper MAPPER = new ObjectMapper();

  private static JsonNode read(String path) throws IOException {
    try (InputStream in = DatasourceDialogWiringTest.class.getResourceAsStream(COMPONENTS + path)) {
      assertNotNull(path, in);
      return MAPPER.readTree(in);
    }
  }

  private static String property(JsonNode field) {
    if (field.hasNonNull("name")) {
      return field.get("name").asText();
    }
    return field.hasNonNull("propertyName") ? field.get("propertyName").asText() : null;
  }

  /** The fields of one dialog, by node name, skipping jcr:primaryType and other plain values. */
  private static Map<String, JsonNode> fields(JsonNode datasource, String dialog) {
    Map<String, JsonNode> fields = new HashMap<>();
    JsonNode content = datasource.path(dialog).path("content");
    Iterator<Map.Entry<String, JsonNode>> it = content.fields();
    while (it.hasNext()) {
      Map.Entry<String, JsonNode> entry = it.next();
      if (entry.getValue().isObject()) {
        fields.put(entry.getKey(), entry.getValue());
      }
    }
    return fields;
  }

  private static List<JsonNode> fieldsWriting(JsonNode datasource, String dialog,
      String property) {
    return fields(datasource, dialog).values().stream()
        .filter(field -> property.equals(property(field)))
        .collect(Collectors.toList());
  }

  /** Danny's call on #2754: the card list Child Pages field for the card button is Button Text. */
  @Test
  public void testCardListChildPagesLabelsTheButtonTextField() throws IOException {
    JsonNode datasource = read("/lists/card-list/datasources/child-pages.json");
    List<JsonNode> fields = fieldsWriting(datasource, "edit", "readMoreText");
    assertEquals(1, fields.size());
    assertEquals("Button Text", fields.get(0).get("label").asText());
  }

  /**
   * HeadingPageTitleDataSource reads headingType (from HeadingStaticDataSource); the dialog wrote
   * level, which nothing reads, so the page title stayed h1 whatever was picked.
   */
  @Test
  public void testPageTitleHeadingLevelWritesHeadingType() throws IOException {
    JsonNode datasource = read("/content/heading/datasources/page-title.json");
    List<JsonNode> fields = fieldsWriting(datasource, "edit", "headingType");
    assertEquals(1, fields.size());
    assertEquals("Heading Level", fields.get(0).get("label").asText());
    assertTrue(fieldsWriting(datasource, "edit", "level").isEmpty());
  }

  /** Card list Tag Search showed Root Path twice, both writing pagesPath. */
  @Test
  public void testCardListTagSearchHasOneRootPathField() throws IOException {
    JsonNode datasource = read("/lists/card-list/datasources/tag-search.json");
    assertEquals(1, fieldsWriting(datasource, "edit", "pagesPath").size());
  }

  /**
   * A Static Cards list's own Heading Level does nothing since #1343 (Danny, 2026-10-05: "if
   * building an adhoc card list, you can choose the header per card"): each hand-built card renders
   * at its own level. The list keeps its create dialog and has no edit dialog, as before the field
   * was added.
   */
  @Test
  public void testStaticCardListOffersNoListHeadingLevel() throws IOException {
    JsonNode datasource = read("/lists/card-list/datasources/default.json");
    assertNull(datasource.get("edit"));
    assertNotNull(datasource.get("create"));
  }

  /** No built-in datasource dialog has two fields writing the same property. */
  @Test
  public void testNoDialogWritesAPropertyTwice() throws IOException, URISyntaxException {
    URL root = DatasourceDialogWiringTest.class.getResource(COMPONENTS);
    assertNotNull(root);
    Path rootPath = Paths.get(root.toURI());
    List<Path> datasources;
    try (Stream<Path> walk = Files.walk(rootPath)) {
      datasources = walk
          .filter(path -> path.getParent() != null
              && "datasources".equals(path.getParent().getFileName().toString()))
          .filter(path -> path.toString().endsWith(".json"))
          .collect(Collectors.toList());
    }
    assertFalse("datasource dialogs found", datasources.isEmpty());
    List<String> duplicates = new ArrayList<>();
    for (Path path : datasources) {
      JsonNode datasource = MAPPER.readTree(path.toFile());
      for (String dialog : new String[]{"edit", "create"}) {
        Map<String, String> seen = new HashMap<>();
        for (Map.Entry<String, JsonNode> field : fields(datasource, dialog).entrySet()) {
          String property = property(field.getValue());
          if (property == null) {
            continue;
          }
          String previous = seen.put(property, field.getKey());
          if (previous != null) {
            duplicates.add(rootPath.relativize(path) + " " + dialog + ": " + previous + " and "
                + field.getKey() + " both write " + property);
          }
        }
      }
    }
    assertTrue(String.join("\n", duplicates), duplicates.isEmpty());
  }
}
