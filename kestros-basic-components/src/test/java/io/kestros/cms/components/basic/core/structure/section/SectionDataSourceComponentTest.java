package io.kestros.cms.components.basic.core.structure.section;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.components.basic.core.BaseDataSourceComponentTest;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class SectionDataSourceComponentTest extends BaseDataSourceComponentTest {

  private static final String SECTION = "/libs/kestros/commons/components/structure/section";

  @Override
  public Map<String, Map<String, String>> getDataSourceMap() {
    Map<String, Map<String, String>> dataSourceMap = super.getDataSourceMap();
    Map<String, String> sectionDataSources = new HashMap<>();
    sectionDataSources.put("default",
        "io.kestros.cms.components.basic.core.structure.section.SectionStaticDataSource");
    dataSourceMap.put(SECTION, sectionDataSources);
    return dataSourceMap;
  }

  @Override
  public String getResourceType() {
    return SECTION;
  }

  @Override
  public void doComponentSetup() {
    setupSamplePage("/content/sites/page", null);
  }

  private SectionDataSourceComponent section(String name, Map<String, Object> properties) {
    properties.put("sling:resourceType", SECTION);
    properties.put("kes:datasource", "default");
    Resource resource = context.create().resource(
        "/content/sites/page/jcr:content/" + name, properties);
    context.request().setResource(resource);
    return context.request().adaptTo(SectionDataSourceComponent.class);
  }

  @Override
  public void testToSyntheticResource() {
    assertNotNull(section("synthetic", new HashMap<>()));
  }

  @Test
  public void testDelegatesBackgroundAndParallax() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("backgroundImagePath", "/content/assets/bg.jpg");
    properties.put("parallax", "true");
    properties.put("parallaxSpeed", "0.3");
    SectionDataSourceComponent section = section("parallax", properties);
    assertNotNull(section);
    assertEquals("/content/assets/bg.jpg", section.getBackgroundImage());
    assertTrue(section.isParallax());
    assertEquals("0.3", section.getParallaxSpeed());
  }

  @Test
  public void testDefaultsWhenNothingSet() {
    SectionDataSourceComponent section = section("plain", new HashMap<>());
    assertNotNull(section);
    assertNull(section.getBackgroundImage());
    assertFalse(section.isParallax());
    assertNull(section.getParallaxSpeed());
  }
}
