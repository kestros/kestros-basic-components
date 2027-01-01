package io.kestros.cms.components.basic.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.content.button.ButtonStaticDataSource;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.image.ImageStaticDataSource;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.content.link.LinkStaticDataSource;
import io.kestros.cms.components.basic.core.lists.cardlist.CardListStaticDataSource;
import io.kestros.cms.components.basic.core.navigation.breadcrumbs.BreadCrumbStaticDataSource;
import io.kestros.cms.components.basic.core.navigation.breadcrumbs.KestrosBreadCrumbImpl;
import io.kestros.cms.components.basic.core.navigation.nav.NavigationItemStaticDataSource;
import io.kestros.cms.components.basic.core.navigation.topnav.KestrosTopNavigationItemImpl;
import io.kestros.cms.components.basic.core.navigation.topnav.TopNavigationItemStaticDataSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

/**
 * An element built in code is written to a synthetic resource, and its component reads the target
 * back from there. Each kind of link has to come back with the target it was built with.
 */
public class SyntheticTargetTest extends BaseSyntheticTest {

  private CardListStaticDataSource dataSource;

  @Override
  public void setupElement() {
    context.currentResource(context.create().resource("/content/parent"));
    dataSource = context.request().adaptTo(CardListStaticDataSource.class);
  }

  @Override
  public void testToSyntheticResource() throws ComponentConfigurationException {
    assertEquals("_blank", stored(link(AnchorTarget.NEW_WINDOW)).getValueMap().get("target"));
    assertEquals("_self", stored(link(AnchorTarget.SAME_WINDOW)).getValueMap().get("target"));
  }

  @Test
  public void testButton() throws ComponentConfigurationException {
    assertEquals(AnchorTarget.NEW_WINDOW,
        read(button(AnchorTarget.NEW_WINDOW), ButtonStaticDataSource.class).getTarget());
    assertEquals(AnchorTarget.SAME_WINDOW,
        read(button(AnchorTarget.SAME_WINDOW), ButtonStaticDataSource.class).getTarget());
  }

  @Test
  public void testImage() throws ComponentConfigurationException {
    assertEquals(AnchorTarget.NEW_WINDOW,
        read(image(AnchorTarget.NEW_WINDOW), ImageStaticDataSource.class).getTarget());
    assertEquals(AnchorTarget.SAME_WINDOW,
        read(image(AnchorTarget.SAME_WINDOW), ImageStaticDataSource.class).getTarget());
  }

  @Test
  public void testLink() throws ComponentConfigurationException {
    assertEquals(AnchorTarget.NEW_WINDOW,
        read(link(AnchorTarget.NEW_WINDOW), LinkStaticDataSource.class).getTarget());
    assertEquals(AnchorTarget.SAME_WINDOW,
        read(link(AnchorTarget.SAME_WINDOW), LinkStaticDataSource.class).getTarget());
  }

  @Test
  public void testBreadCrumb() throws ComponentConfigurationException {
    KestrosBreadCrumbImpl breadCrumb = new KestrosBreadCrumbImpl(link(AnchorTarget.NEW_WINDOW),
        true, false, dataSource, "breadcrumb", "breadcrumbElement");

    assertEquals(AnchorTarget.NEW_WINDOW,
        read(breadCrumb, BreadCrumbStaticDataSource.class).getTarget());
  }

  @Test
  public void testTopNavigationItem() throws ComponentConfigurationException {
    KestrosTopNavigationItemImpl item = new KestrosTopNavigationItemImpl(
        link(AnchorTarget.NEW_WINDOW), Collections.emptyList(), dataSource, "topNavItem",
        "topNavItemElement");

    assertEquals(AnchorTarget.NEW_WINDOW,
        read(item, TopNavigationItemStaticDataSource.class).getTarget());
  }

  // No class builds a navigation item in code, so it reads a link's properties here.
  @Test
  public void testNavigationItem() throws ComponentConfigurationException {
    assertEquals(AnchorTarget.NEW_WINDOW,
        read(link(AnchorTarget.NEW_WINDOW), NavigationItemStaticDataSource.class).getTarget());
  }

  @Test
  public void testStoredLinkKeepsItsTarget() {
    assertEquals(AnchorTarget.NEW_WINDOW, storedLinkTarget("new-tab", "openInNewTab", true));
    assertEquals(AnchorTarget.SAME_WINDOW, storedLinkTarget("same-tab", "openInNewTab", false));
    assertEquals(AnchorTarget.NEW_WINDOW, storedLinkTarget("blank", "target", "_blank"));
    assertEquals(AnchorTarget.SAME_WINDOW, storedLinkTarget("self", "target", "_self"));
    assertEquals(AnchorTarget.SAME_WINDOW, storedLinkTarget("neither", "text", "Link"));
  }

  private AnchorTarget storedLinkTarget(String name, String property, Object value) {
    Map<String, Object> properties = new HashMap<>();
    properties.put(property, value);
    Resource resource = context.create().resource("/content/links/" + name, properties);
    return resource.adaptTo(LinkStaticDataSource.class).getTarget();
  }

  private KestrosButtonImpl button(AnchorTarget target) throws ComponentConfigurationException {
    return new KestrosButtonImpl("Text", "/content/page.html", null, target, null, null, null,
        null, false, dataSource, "button", "buttonElement");
  }

  private KestrosImageImpl image(AnchorTarget target) throws ComponentConfigurationException {
    return new KestrosImageImpl("/content/assets/image.jpg", "Alt text", null, null,
        "/content/page.html", null, null, target, dataSource, "image", "imageElement",
        assetRetrievalService);
  }

  private KestrosLinkImpl link(AnchorTarget target) throws ComponentConfigurationException {
    return new KestrosLinkImpl("Text", "/content/page.html", null, target, null, null, null, null,
        dataSource, "link", "linkElement");
  }

  private Resource stored(KestrosBasicComponentElement element) {
    return element.toSyntheticResource(getResourceResolver(), "/parent");
  }

  private <T> T read(KestrosBasicComponentElement element, Class<T> type) {
    T model = stored(element).adaptTo(type);
    assertNotNull(model);
    return model;
  }
}
