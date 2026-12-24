package io.kestros.cms.components.basic.core.structure.section;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class SectionStaticDataSourceTest {

  @Rule
  public SlingContext context = new SlingContext();

  @Before
  public void setUp() {
    context.addModelsForPackage("io.kestros");
    context.registerService(ComponentVariationRetrievalService.class,
        mock(ComponentVariationRetrievalService.class));
    context.registerService(ComponentUiFrameworkViewRetrievalService.class,
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  private SectionStaticDataSource section(String name, Map<String, Object> properties) {
    properties.put("sling:resourceType", "/libs/kestros/commons/components/structure/section");
    Resource resource = context.create().resource("/content/sections/" + name, properties);
    return resource.adaptTo(SectionStaticDataSource.class);
  }

  @Test
  public void testDefaultsWhenNothingSet() {
    SectionStaticDataSource section = section("empty", new HashMap<>());
    assertNull(section.getBackgroundImage());
    assertFalse(section.isParallax());
    assertNull(section.getParallaxSpeed());
    assertTrue(section.getChildElements().isEmpty());
  }

  @Test
  public void testGetBackgroundImageReadsDialogProperty() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("backgroundImagePath", "/content/assets/bg.jpg");
    assertEquals("/content/assets/bg.jpg", section("dialog", properties).getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImageFallsBackToOlderProperty() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("backgroundImage", "/content/assets/old.jpg");
    assertEquals("/content/assets/old.jpg", section("older", properties).getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImagePrefersDialogProperty() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("backgroundImagePath", "/content/assets/bg.jpg");
    properties.put("backgroundImage", "/content/assets/old.jpg");
    assertEquals("/content/assets/bg.jpg", section("both", properties).getBackgroundImage());
  }

  @Test
  public void testParallax() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("parallax", "true");
    properties.put("parallaxSpeed", "0.3");
    SectionStaticDataSource section = section("parallax", properties);
    assertTrue(section.isParallax());
    assertEquals("0.3", section.getParallaxSpeed());
  }

  @Test
  public void testParallaxBooleanProperty() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("parallax", Boolean.TRUE);
    assertTrue(section("parallax-bool", properties).isParallax());
  }

  @Test
  public void testParallaxFalse() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("parallax", "false");
    assertFalse(section("parallax-off", properties).isParallax());
  }
}
