package io.kestros.cms.components.basic.core.structure.accordion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.structure.KestrosAccordionPanel;
import io.kestros.cms.components.basic.core.BaseDataSourceComponentTest;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import io.kestros.cms.components.basic.core.lists.cardlist.CardListStaticDataSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class AccordionPanelDataSourceComponentTest extends BaseDataSourceComponentTest {

  private AccordionPanelDataSourceComponent authoredPanel;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public String getResourceType() {
    return KestrosAccordionPanel.RESOURCE_TYPE;
  }

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
    context.create().resource(KestrosText.RESOURCE_TYPE, "jcr:primaryType",
        "kes:ComponentType");
    properties.put("sling:resourceType", KestrosAccordionPanel.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    properties.put("panelTitle", "Authored Panel");
    Resource resource = context.create().resource(
        "/content/sites/page/jcr:content/accordion/panel-1", properties);
    Map<String, Object> textProperties = new HashMap<>();
    textProperties.put("sling:resourceType", KestrosText.RESOURCE_TYPE);
    textProperties.put("text", "First");
    context.create().resource("/content/sites/page/jcr:content/accordion/panel-1/text-1",
        textProperties);
    textProperties.put("text", "Second");
    context.create().resource("/content/sites/page/jcr:content/accordion/panel-1/text-2",
        textProperties);
    context.request().setResource(resource);
    authoredPanel = context.request().adaptTo(AccordionPanelDataSourceComponent.class);
  }

  @Override
  public void testToSyntheticResource() {
    assertNotNull(authoredPanel.toSyntheticResource(context.resourceResolver(),
        "/synthetics/content/sites/page/jcr:content/accordion"));
  }

  @Test
  public void testGetChildrenWhenAuthored() {
    assertNotNull(authoredPanel);
    assertEquals("Authored Panel", authoredPanel.getTitle());
    List<Resource> children = authoredPanel.getChildren();
    assertEquals(2, children.size());
    assertEquals("First", children.get(0).getValueMap().get("text", String.class));
    assertEquals("Second", children.get(1).getValueMap().get("text", String.class));
  }

  @Test
  public void testGetChildrenWhenCodeBuilt() throws ComponentConfigurationException {
    Resource parent = context.create().resource("/content/sites/page/jcr:content/lorem");
    context.request().setResource(parent);
    CardListStaticDataSource dataSource = context.request().adaptTo(CardListStaticDataSource.class);
    List<KestrosBasicComponentElement> children = new ArrayList<>();
    children.add(new KestrosTextImpl("Body", dataSource, "panelText", "text"));
    KestrosAccordionPanelImpl panel = new KestrosAccordionPanelImpl("Code Panel", false, false,
        "Code Panel", children, dataSource, "accordionPanel", "panelElement");

    Resource syntheticPanel = panel.toSyntheticResource(context.resourceResolver(),
        "/content/sites/page/jcr:content/lorem");
    context.request().setResource(syntheticPanel);
    AccordionPanelDataSourceComponent component = context.request().adaptTo(
        AccordionPanelDataSourceComponent.class);

    assertNotNull(component);
    List<Resource> childResources = component.getChildren();
    assertEquals(1, childResources.size());
    assertEquals("Body", childResources.get(0).getValueMap().get("text", String.class));
  }

  private String idOfCodeBuiltPanel(final Resource accordion, final String name)
      throws ComponentConfigurationException {
    context.request().setResource(accordion);
    CardListStaticDataSource dataSource = context.request().adaptTo(CardListStaticDataSource.class);
    KestrosAccordionPanelImpl panel = new KestrosAccordionPanelImpl("Code Panel", false, false,
        "Code Panel", dataSource, "accordionPanel", name);
    context.request().setResource(
        panel.toSyntheticResource(context.resourceResolver(), accordion.getPath()));
    return context.request().adaptTo(AccordionPanelDataSourceComponent.class).getId();
  }

  @Test
  public void testGetIdWhenCodeBuilt() throws ComponentConfigurationException {
    Resource first = context.create().resource("/content/sites/page/jcr:content/lorem-1");
    Resource second = context.create().resource("/content/sites/page/jcr:content/lorem-2");

    String id = idOfCodeBuiltPanel(first, "lorem-panel-0");

    assertNotNull(id);
    assertEquals(id, idOfCodeBuiltPanel(first, "lorem-panel-0"));
    assertNotEquals(id, idOfCodeBuiltPanel(first, "lorem-panel-1"));
    assertNotEquals(id, idOfCodeBuiltPanel(second, "lorem-panel-0"));
  }
}
