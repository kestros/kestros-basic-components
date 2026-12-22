package io.kestros.cms.components.basic.core.navigation.topnav;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import io.kestros.cms.components.basic.api.navigation.KestrosTopNavigationItem;
import io.kestros.cms.components.basic.core.SyntheticResourceWrapper;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.SyntheticResource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class TopNavigationItemStaticDataSourceTest {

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

  @Test
  public void testGetNavigationItemsReturnsChildItemsOnly() {
    Resource item = context.create().resource("/content/nav/item", itemProperties("Parent"));
    context.create().resource(item.getPath() + "/child-1", itemProperties("One"));
    context.create().resource(item.getPath() + "/child-2", itemProperties("Two"));
    context.create().resource(item.getPath() + "/child-3", itemProperties("Three"));
    Map<String, Object> other = new HashMap<>();
    other.put("sling:resourceType", "/libs/kestros/commons/components/content/heading");
    context.create().resource(item.getPath() + "/heading", other);
    context.create().resource(item.getPath() + "/plain", "jcr:primaryType", "nt:unstructured");

    TopNavigationItemStaticDataSource dataSource = item.adaptTo(TopNavigationItemStaticDataSource.class);

    assertNotNull(dataSource);
    List<KestrosTopNavigationItem> items = dataSource.getNavigationItems();
    assertEquals(3, items.size());
    assertEquals("One", items.get(0).getText());
    assertEquals("Two", items.get(1).getText());
    assertEquals("Three", items.get(2).getText());
  }

  @Test
  public void testGetNavigationItemsWhenNoChildren() {
    Resource item = context.create().resource("/content/nav/leaf", itemProperties("Leaf"));

    assertEquals(0, item.adaptTo(TopNavigationItemStaticDataSource.class).getNavigationItems().size());
  }

  @Test
  public void testGetNavigationItemsKeepsSyntheticSubItems() {
    Resource grandchild = synthetic("/synthetics/item/child/grandchild", Map.of());
    Resource child = synthetic("/synthetics/item/child", Map.of("grandchild", grandchild));
    Resource item = synthetic("/synthetics/item", Map.of("child", child));

    TopNavigationItemStaticDataSource dataSource = context.getService(
        org.apache.sling.models.factory.ModelFactory.class).createModel(item, TopNavigationItemStaticDataSource.class);

    List<KestrosTopNavigationItem> children = dataSource.getNavigationItems();
    assertEquals(1, children.size());
    assertEquals(1, children.get(0).getNavigationItems().size());
    assertEquals("/synthetics/item/child/grandchild",
        children.get(0).getNavigationItems().get(0).getResource().getPath());
  }

  private Resource synthetic(String path, Map<String, Resource> children) {
    Resource resource = new SyntheticResource(context.resourceResolver(), path,
        KestrosTopNavigationItem.RESOURCE_TYPE);
    return new SyntheticResourceWrapper(resource, new LinkedHashMap<>(children));
  }

  private Map<String, Object> itemProperties(String text) {
    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosTopNavigationItem.RESOURCE_TYPE);
    properties.put("text", text);
    return properties;
  }
}
