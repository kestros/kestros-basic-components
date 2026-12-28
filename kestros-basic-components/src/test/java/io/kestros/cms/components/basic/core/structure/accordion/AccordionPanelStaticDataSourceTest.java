package io.kestros.cms.components.basic.core.structure.accordion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import io.kestros.cms.components.basic.core.SyntheticResourceWrapper;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class AccordionPanelStaticDataSourceTest extends BaseDataSourceTest {

  private AccordionPanelStaticDataSource panelDataSource;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentSetup() {
    properties.put("panelTitle", "Authored Panel");
    Resource resource = context.create().resource("/content/page/jcr:content/accordion/panel-1",
        properties);
    Map<String, Object> textProperties = new HashMap<>();
    textProperties.put("sling:resourceType", KestrosText.RESOURCE_TYPE);
    textProperties.put("text", "First");
    context.create().resource("/content/page/jcr:content/accordion/panel-1/text-1",
        textProperties);
    textProperties.put("text", "Second");
    context.create().resource("/content/page/jcr:content/accordion/panel-1/text-2",
        textProperties);
    context.request().setResource(resource);
    panelDataSource = context.request().adaptTo(AccordionPanelStaticDataSource.class);
  }

  @Override
  public void doComponentTypeSetup() {
    context.create().resource(KestrosText.RESOURCE_TYPE, "jcr:primaryType",
        "kes:ComponentType");
  }

  @Override
  public void testToSyntheticResource() {
    assertNotNull(panelDataSource.toSyntheticResource(context.resourceResolver(), "/test"));
  }

  @Test
  public void testGetChildrenReturnsAuthoredJcrChildren() {
    List<Resource> children = panelDataSource.getChildren();
    assertEquals(2, children.size());
    assertEquals("text-1", children.get(0).getName());
    assertEquals("text-2", children.get(1).getName());
  }

  @Test
  public void testGetChildrenLeavesOutChildWithNoComponentType() {
    Resource panel = context.create().resource("/content/page/jcr:content/accordion/panel-2",
        properties);
    context.create().resource("/content/page/jcr:content/accordion/panel-2/text",
        "jcr:primaryType", "nt:unstructured", "sling:resourceType", KestrosText.RESOURCE_TYPE);
    context.create().resource("/content/page/jcr:content/accordion/panel-2/not-a-component",
        "jcr:primaryType", "nt:unstructured");

    List<Resource> children = panel.adaptTo(AccordionPanelStaticDataSource.class).getChildren();

    assertEquals(1, children.size());
    assertEquals("text", children.get(0).getName());
  }

  @Test
  public void testGetChildrenLeavesOutChildWhoseComponentTypeDoesNotExist() {
    Resource panel = context.create().resource("/content/page/jcr:content/accordion/panel-2",
        properties);
    context.create().resource("/content/page/jcr:content/accordion/panel-2/removed",
        "jcr:primaryType", "nt:unstructured", "sling:resourceType", "site/components/removed");

    assertEquals(0,
        panel.adaptTo(AccordionPanelStaticDataSource.class).getChildren().size());
  }

  @Test
  public void testGetChildrenLeavesOutChildThatIsNotABaseComponent() {
    Resource child = mock(Resource.class);
    Resource panel = new SyntheticResourceWrapper(
        context.resourceResolver().getResource("/content/page/jcr:content/accordion/panel-1"),
        Collections.singletonMap("child", child));
    context.request().setResource(panel);

    assertEquals(0,
        context.request().adaptTo(AccordionPanelStaticDataSource.class).getChildren().size());
  }

  @Test
  public void testGetChildElementsIsEmpty() {
    assertEquals(0, panelDataSource.getChildElements().size());
  }

  @Test
  public void testGetTitle() {
    assertEquals("Authored Panel", panelDataSource.getTitle());
  }

  private String idOfPanelAt(final String path, final String storedId) {
    Map<String, Object> panelProperties = new HashMap<>();
    panelProperties.put("id", storedId);
    Resource resource = storedId == null ? context.create().resource(path)
        : context.create().resource(path, panelProperties);
    return idOf(resource);
  }

  private String idOf(final Resource resource) {
    context.request().setResource(resource);
    return context.request().adaptTo(AccordionPanelStaticDataSource.class).getId();
  }

  /** Bootstrap uses the id in a selector, and the path holds characters a selector cannot. */
  @Test
  public void testGetIdIsValidInACssSelectorWhenNoneIsStored() {
    String id = panelDataSource.getId();
    assertNotNull(id);
    assertTrue(id, id.matches("[A-Za-z][A-Za-z0-9_-]*"));
  }

  @Test
  public void testGetIdIsTheSameOnEveryLoad() {
    String id = panelDataSource.getId();
    assertNotNull(id);
    assertEquals(id, idOf(context.resourceResolver().getResource(
        "/content/page/jcr:content/accordion/panel-1")));
  }

  @Test
  public void testGetIdDiffersBetweenPanels() {
    String accordionPath = "/content/page/jcr:content/accordion";
    Set<String> ids = new HashSet<>();
    ids.add(panelDataSource.getId());
    ids.add(idOfPanelAt(accordionPath + "/panel-2", null));
    // Same panel name in a second accordion.
    ids.add(idOfPanelAt(accordionPath + "-2/panel-1", null));
    // Same text once the separators are dropped.
    ids.add(idOfPanelAt(accordionPath + "/2-panel-1", null));
    assertEquals(4, ids.size());
  }

  @Test
  public void testGetIdKeepsAStoredId() {
    assertEquals("my-panel",
        idOfPanelAt("/content/page/jcr:content/accordion/panel-with-id", "my-panel"));
  }

  @Test
  public void testGetIdWhenTheStoredIdIsBlank() {
    assertNotEquals("",
        idOfPanelAt("/content/page/jcr:content/accordion/panel-blank-id", " ").trim());
  }
}
