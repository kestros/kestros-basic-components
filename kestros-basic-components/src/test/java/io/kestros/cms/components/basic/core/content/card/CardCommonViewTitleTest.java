package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.io.IOUtils;
import org.junit.Before;
import org.junit.Test;

/**
 * The built-in card view prints a card's title in the heading tag of its level (#2788). The
 * rendered page is covered by card-title-empty-framework.spec.ts in kestros-frontend-tests.
 */
public class CardCommonViewTitleTest {

  private static final String VIEW
          = "/libs/kestros/commons/components/content/card/common/content.html";

  private static final Pattern TITLE = Pattern.compile(
          "<([\\w-]+)([^<>]*)>\\$\\{card\\.titleElement\\.headingText}</\\1>");

  private String tag;
  private String attributes;

  @Before
  public void setUp() throws IOException {
    try (InputStream in = CardCommonViewTitleTest.class.getResourceAsStream(VIEW)) {
      assertNotNull(VIEW, in);
      Matcher matcher = TITLE.matcher(IOUtils.toString(in, StandardCharsets.UTF_8));
      assertTrue("the view prints the title", matcher.find());
      tag = matcher.group(1);
      attributes = matcher.group(2);
    }
  }

  @Test
  public void testTitleUsesTheHeadingTagOfItsLevel() {
    assertEquals("h2", tag);
    assertTrue(attributes,
            attributes.contains("data-sly-element=\"${card.titleElement.headingType}\""));
  }

  /** A card made from an asset with no title has a title element with no text. */
  @Test
  public void testNoHeadingWhenTheTitleHasNoText() {
    assertTrue(attributes,
            attributes.contains("data-sly-test=\"${card.titleElement.headingText}\""));
  }
}
