package io.kestros.cms.components.basic.core.navigation.nav;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.components.basic.api.navigation.KestrosNavigationItem;
import io.kestros.cms.components.basic.core.BaseDataSourceComponentTest;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class NavigationItemDataSourceComponentTest extends BaseDataSourceComponentTest {

  private NavigationItemDataSourceComponent navigationItem;

  @Override
  public String getResourceType() {
    return KestrosNavigationItem.RESOURCE_TYPE;
  }

  @Override
  public void doComponentSetup() {
    setupSamplePage("/content/sites/page", null);

    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    Resource resource = context.create().resource(
        "/content/sites/page/child-3/jcr:content/nav/item", properties);

    Map<String, Object> childProperties = new HashMap<>();
    childProperties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    context.create().resource(resource.getPath() + "/child-1", childProperties);
    context.create().resource(resource.getPath() + "/child-2", childProperties);
    context.create().resource(resource.getPath() + "/child-3", childProperties);

    context.request().setResource(resource);
    navigationItem = context.request().adaptTo(NavigationItemDataSourceComponent.class);
  }

  @Override
  public void testToSyntheticResource() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    Resource itemResource = context.create().resource(
        "/content/sites/page/child-3/jcr:content/nav/item-no-children", properties);
    context.request().setResource(itemResource);
    NavigationItemDataSourceComponent itemNoChildren = context.request().adaptTo(
        NavigationItemDataSourceComponent.class);
    assertNotNull(itemNoChildren.toSyntheticResource(context.resourceResolver(), "/test"));
    assertEquals("/synthetics/test/item-no-children",
        itemNoChildren.toSyntheticResource(context.resourceResolver(), "/test").getPath());
  }

  @Test
  public void testGetNavigationItemsWhenDataSourceHasNoChildren() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    Resource itemResource = context.create().resource(
        "/content/sites/page/child-3/jcr:content/nav/item-static", properties);
    context.request().setResource(itemResource);
    NavigationItemDataSourceComponent staticItem = context.request().adaptTo(
        NavigationItemDataSourceComponent.class);
    assertEquals(0, staticItem.getNavigationItems().size());
  }

  @Test
  public void testGetNavigationItemsReturnsChildrenFromDataSource() {
    assertNotNull(navigationItem);
    assertEquals(3, navigationItem.getNavigationItems().size());
  }

  @Test
  public void testGetNavigationItemLinksReturnsChildrenFromDataSource() {
    assertEquals(3, navigationItem.getNavigationItemLinks().size());
  }

  @Test
  public void testIsActiveWhenTheItemLinksToTheRequestedPage() {
    assertEquals(Boolean.TRUE, requestedItem("item-current", "/content/sites/page.html")
        .isActive());
  }

  @Test
  public void testIsActiveWhenTheItemLinksToAnotherPage() {
    assertEquals(Boolean.FALSE, requestedItem("item-other", "/content/sites/other.html")
        .isActive());
  }

  @Test
  public void testIsActiveWhenTheHrefIsAHash() {
    assertEquals(Boolean.FALSE, requestedItem("item-hash", "#").isActive());
  }

  private NavigationItemDataSourceComponent requestedItem(String name, String href) {
    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    properties.put("href", href);
    Resource itemResource = context.create().resource(
        "/content/sites/page/child-3/jcr:content/nav/" + name, properties);
    context.request().setPathInfo("/content/sites/page.html");
    context.request().setResource(itemResource);
    NavigationItemDataSourceComponent item = context.request().adaptTo(
        NavigationItemDataSourceComponent.class);
    assertNotNull(item);
    return item;
  }
}
