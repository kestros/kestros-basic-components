package io.kestros.cms.components.basic.core.navigation.nav;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.api.navigation.KestrosNavigationItem;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import io.kestros.cms.components.basic.core.SyntheticResourceWrapper;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.SyntheticResource;
import org.junit.Test;

/**
 * KestrosNavigationItem.isActive() is declared @Nonnull and both implementations returned null
 * from it, so anything unboxing the result threw. The interface now carries the default the
 * sibling top-navigation interface already used.
 */
public class NavigationItemStaticDataSourceTest extends BaseDataSourceTest {

  private NavigationItemStaticDataSource navigationItem;
  private Resource resource;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
  }

  @Override
  public void testToSyntheticResource() throws AssetCollectionRetrievalException {
  }

  @Test
  public void testIsActiveWhenTheHrefIsNotTheRequestedPage() {
    context.request().setPathInfo("/content/sites/test.html");
    properties.put("href", "/content/sites/other.html");
    resource = context.create().resource("/content/nav/item-inactive", properties);
    context.request().setResource(resource);
    navigationItem = context.request().adaptTo(NavigationItemStaticDataSource.class);

    assertEquals(Boolean.FALSE, navigationItem.isActive());
  }

  @Test
  public void testIsActiveWhenThereIsNoHref() {
    context.request().setPathInfo("/content/sites/test.html");
    resource = context.create().resource("/content/nav/item-no-href", properties);
    context.request().setResource(resource);
    navigationItem = context.request().adaptTo(NavigationItemStaticDataSource.class);

    assertEquals(Boolean.FALSE, navigationItem.isActive());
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
  public void testIsActiveWhenTheRequestedItemHasNoHref() {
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
