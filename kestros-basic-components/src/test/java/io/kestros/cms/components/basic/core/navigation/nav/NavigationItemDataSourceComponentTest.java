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

  private static final String CHILD_READING_DATASOURCE = "child-reading";

  private NavigationItemDataSourceComponent navigationItem;

  @Override
  public String getResourceType() {
    return KestrosNavigationItem.RESOURCE_TYPE;
  }

  @Override
  public Map<String, Map<String, String>> getDataSourceMap() {
    Map<String, Map<String, String>> dataSourceMap = super.getDataSourceMap();
    Map<String, String> navigationItemDataSources = new HashMap<>(
        dataSourceMap.get(KestrosNavigationItem.RESOURCE_TYPE));
    navigationItemDataSources.put(CHILD_READING_DATASOURCE,
        ChildReadingNavigationItemTestDataSource.class.getName());
    dataSourceMap.put(KestrosNavigationItem.RESOURCE_TYPE, navigationItemDataSources);
    return dataSourceMap;
  }

  @Override
  public void doComponentSetup() {
    setupSamplePage("/content/sites/page", null);

    Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosNavigationItem.RESOURCE_TYPE);
    properties.put("kes:datasource", CHILD_READING_DATASOURCE);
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
}
