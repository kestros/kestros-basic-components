package io.kestros.cms.components.basic.core.navigation.nav;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.components.basic.api.navigation.KestrosNavigation;
import io.kestros.cms.components.basic.api.navigation.KestrosNavigationItem;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class NavigationStaticDataSourceTest extends BaseDataSourceTest {

  private static final String NAVIGATION = "/content/page/jcr:content/navigation";
  private static final String SHORT_ITEM_TYPE =
      "kestros/commons/components/navigation/navigation-item";

  private NavigationStaticDataSource dataSource;

  @Override
  public void doComponentSetup() {
    context.request().setResource(context.create().resource(NAVIGATION, new HashMap<>()));
    dataSource = context.request().adaptTo(NavigationStaticDataSource.class);
  }

  @Override
  public void testToSyntheticResource() {
    final Resource synthetic =
        dataSource.toSyntheticResource(context.resourceResolver(), "/content/page/jcr:content");
    assertEquals(KestrosNavigation.RESOURCE_TYPE, synthetic.getResourceType());
  }

  @Test
  public void testGetNavigationLinkElementsWhenItemsHaveTheFullType() {
    createChild("one", KestrosNavigationItem.RESOURCE_TYPE);
    createChild("two", KestrosNavigationItem.RESOURCE_TYPE);

    assertEquals(List.of("one", "two"), getLinkTexts());
  }

  @Test
  public void testGetNavigationLinkElementsWhenItemsHaveTheShortType() {
    createChild("one", SHORT_ITEM_TYPE);
    createChild("two", SHORT_ITEM_TYPE);

    assertEquals(List.of("one", "two"), getLinkTexts());
  }

  @Test
  public void testGetNavigationLinkElementsKeepsTheOrderWhenTypesAreMixed() {
    createChild("one", SHORT_ITEM_TYPE);
    createChild("two", KestrosNavigationItem.RESOURCE_TYPE);
    createChild("three", SHORT_ITEM_TYPE);

    assertEquals(List.of("one", "two", "three"), getLinkTexts());
  }

  @Test
  public void testGetNavigationLinkElementsWhenAnItemTypeExtendsTheItemType() {
    context.create().resource("/apps/site/components/navigation-item",
        "sling:resourceSuperType", SHORT_ITEM_TYPE);
    createChild("one", "site/components/navigation-item");

    assertEquals(List.of("one"), getLinkTexts());
  }

  @Test
  public void testGetNavigationLinkElementsSkipsChildrenOfOtherTypes() {
    createChild("one", SHORT_ITEM_TYPE);
    createChild("top", "kestros/commons/components/navigation/top-navigation-item");
    createChild("heading", "/libs/kestros/commons/components/content/heading");
    context.create().resource(NAVIGATION + "/plain", "jcr:primaryType", "nt:unstructured",
        "text", "plain");

    assertEquals(List.of("one"), getLinkTexts());
  }

  @Test
  public void testGetNavigationLinkElementsWhenThereAreNone() {
    assertTrue(dataSource.getNavigationLinkElements().isEmpty());
  }

  private void createChild(final String text, final String resourceType) {
    context.create().resource(NAVIGATION + "/" + text, "sling:resourceType", resourceType,
        "text", text);
  }

  private List<String> getLinkTexts() {
    return dataSource.getNavigationLinkElements().stream().map(KestrosNavigationItem::getText)
        .collect(Collectors.toList());
  }
}
