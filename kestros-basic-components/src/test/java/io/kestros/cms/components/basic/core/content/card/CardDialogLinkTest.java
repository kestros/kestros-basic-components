package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Test;

/**
 * The Static card's edit box has a Link of the card's own, apart from its button's (#2824).
 */
public class CardDialogLinkTest {

  private static final String DATASOURCE =
          "/libs/kestros/commons/components/content/card/datasources/default.json";

  private static JsonNode fields() throws IOException {
    try (InputStream in = CardDialogLinkTest.class.getResourceAsStream(DATASOURCE)) {
      assertNotNull(DATASOURCE, in);
      return new ObjectMapper().readTree(in).path("edit").path("content");
    }
  }

  @Test
  public void testLinkFieldSavesWhatTheCardReads() throws IOException {
    final JsonNode link = fields().path("link");

    assertEquals("Link", link.path("label").asText());
    assertEquals("linkHref", link.path("name").asText());
    assertTrue(link.path("sling:resourceType").asText().endsWith("/pathfield"));
  }

  @Test
  public void testLinkFieldSaysItDependsOnTheLayout() throws IOException {
    assertEquals("The link only works when the card's layout uses it.",
            fields().path("link").path("description").asText());
  }

  @Test
  public void testButtonFieldsAreUnchanged() throws IOException {
    assertEquals("Button Label", fields().path("label").path("label").asText());
    assertEquals("text", fields().path("label").path("name").asText());
    assertEquals("Button Link", fields().path("href").path("label").asText());
    assertEquals("href", fields().path("href").path("name").asText());
  }
}
