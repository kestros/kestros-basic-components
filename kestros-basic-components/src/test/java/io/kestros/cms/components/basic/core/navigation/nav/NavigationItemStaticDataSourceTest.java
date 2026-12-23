package io.kestros.cms.components.basic.core.navigation.nav;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import io.kestros.cms.components.basic.api.navigation.KestrosNavigationItem;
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

public class NavigationItemStaticDataSourceTest {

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

    NavigationItemStaticDataSource dataSource = item.adaptTo(NavigationItemStaticDataSource.class);

    assertNotNull(dataSource);
    List<KestrosNavigationItem> items = dataSource.getNavigationItems();
    assertEquals(3, items.size());
    assertEquals("One", items.get(0).getText());
    assertEquals("Two", items.get(1).getText());
    assertEquals("Three", items.get(2).getText());
  }

  @Test
  public void testGetNavigationItemsWhenNoChildren() {
    Resource item = context.create().resource("/content/nav/leaf", itemProperties("Leaf"));

    assertEquals(0, item.adaptTo(NavigationItemStaticDataSource.class).getNavigationItems().size());
  }

  @Test
  public void testGetNavigationItemsKeepsSyntheticSubItems() {
    Resource grandchild = synthetic("/synthetics/item/child/grandchild", Map.of());
    Resource child = synthetic("/synthetics/item/child", Map.of("grandchild", grandchild));
    Resource item = synthetic("/synthetics/item", Map.of("child", child));

    NavigationItemStaticDataSource dataSource = context.getService(
        org.apache.sling.models.factory.ModelFactory.class).createModel(item, NavigationItemStaticDataSource.class);

    List<KestrosNavigationItem> children = dataSource.getNavigationItems();
    assertEquals(1, children.size());
    assertEquals(1, children.get(0).getNavigationItems().size());
    assertEquals("/synthetics/item/child/grandchild",
        children.get(0).getNavigationItems().get(0).getResource().getPath());
  }

  @Test
  public void testIsActiveWhenTheItemLinksToTheRequestedPage() {
    assertEquals(Boolean.TRUE, requestedItem("/content/sites/site/page.html",
        "/content/sites/site/page.html").isActive());
  }

  @Test
  public void testIsActiveWhenTheHrefHasNoExtension() {
    assertEquals(Boolean.TRUE, requestedItem("/content/sites/site/page.html",
        "/content/sites/site/page").isActive());
  }

  @Test
  public void testIsActiveWhenTheItemLinksToAnotherPage() {
    assertEquals(Boolean.FALSE, requestedItem("/content/sites/site/page.html",
        "/content/sites/site/other.html").isActive());
  }

  @Test
  public void testIsActiveWhenTheItemLinksToTheSectionAboveThePage() {
    assertEquals(Boolean.FALSE, requestedItem("/content/sites/site/section/page.html",
        "/content/sites/site/section.html").isActive());
  }

  @Test
  public void testIsActiveWhenTheHrefIsAHash() {
    assertEquals(Boolean.FALSE, requestedItem("/content/sites/site/page.html", "#").isActive());
  }

  @Test
  public void testIsActiveWhenThereIsNoHref() {
    assertEquals(Boolean.FALSE, requestedItem("/content/sites/site/page.html", null).isActive());
  }

  @Test
  public void testIsActiveWhenThereIsNoRequest() {
    Map<String, Object> properties = itemProperties("Page");
    properties.put("href", "/content/sites/site/page.html");
    Resource item = context.create().resource("/content/nav/no-request", properties);

    assertEquals(Boolean.FALSE, item.adaptTo(NavigationItemStaticDataSource.class).isActive());
  }

  private NavigationItemStaticDataSource requestedItem(String requestedPath, String href) {
    Map<String, Object> properties = itemProperties("Page");
    if (href != null) {
      properties.put("href", href);
    }
    Resource item = context.create().resource("/content/nav/requested", properties);
    context.request().setPathInfo(requestedPath);
    context.request().setResource(item);
    NavigationItemStaticDataSource dataSource = context.request().adaptTo(
        NavigationItemStaticDataSource.class);
    assertNotNull(dataSource);
    return dataSource;
  }

  private Resource synthetic(String path, Map<String, Resource> children) {
    Resource resource = new SyntheticResource(context.resourceResolver(), path,
        KestrosNavigationItem.RESOURCE_TYPE);
    return new SyntheticResourceWrapper(resource, new LinkedHashMap<>(children));
  }

  private Map<String, Object> itemProperties(String text) {
    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    properties.put("text", text);
    return properties;
  }
}
