package io.kestros.cms.components.basic.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.content.button.ButtonStaticDataSource;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.card.CardPageDataSource;
import io.kestros.cms.components.basic.core.content.card.KestrosCardImpl;
import io.kestros.cms.components.basic.core.content.image.ImageStaticDataSource;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.content.link.LinkStaticDataSource;
import io.kestros.cms.components.basic.core.lists.cardlist.CardListStaticDataSource;
import io.kestros.cms.components.basic.core.lists.linklist.LinkListChildPageDataSource;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

/**
 * Each component that writes a link, rendered on a published page: links into the same site come
 * out short.
 */
public class PublishedComponentLinksTest extends BaseSyntheticTest {

  private static final String ACME = "/public/sites/acme";
  private static final String SHORT = "/public/sites/short";
  private static final String AUTHOR = "/content/sites/acme";

  private int componentCount = 0;

  @Override
  public void setupElement() {
    publishedSite(ACME, null);
    publishedSite(SHORT, false);
  }

  private void publishedSite(String path, Boolean linksEndInHtml) {
    Map<String, Object> pageProperties = new HashMap<>();
    pageProperties.put("jcr:primaryType", "kes:Page");
    Map<String, Object> rootContent = new HashMap<>();
    rootContent.put("kes:theme", "/etc/ui-frameworks/my-framework/themes/my-theme");
    if (linksEndInHtml != null) {
      rootContent.put(LinkUtils.LINKS_END_IN_HTML_PROPERTY, linksEndInHtml);
    }
    context.create().resource(path, pageProperties);
    context.create().resource(path + "/jcr:content", rootContent);
    Map<String, Object> pageContent = new HashMap<>();
    pageContent.put("jcr:title", "About");
    for (String page : new String[]{"/index", "/about", "/about/team"}) {
      context.create().resource(path + page, pageProperties);
      context.create().resource(path + page + "/jcr:content", pageContent);
    }
  }

  @Override
  public void testToSyntheticResource() {
    assertNotNull(context.resourceResolver().getResource(ACME + "/about"));
  }

  private Resource component(String site, String name, Map<String, Object> properties) {
    Resource resource = context.create().resource(site + "/index/jcr:content/" + name,
        properties);
    context.request().setResource(resource);
    context.currentResource(resource);
    return resource;
  }

  private Map<String, Object> href(String href) {
    Map<String, Object> properties = new HashMap<>();
    properties.put("href", href);
    return properties;
  }

  private BaseContentPage page(String path) {
    return context.resourceResolver().getResource(path).adaptTo(BaseContentPage.class);
  }

  @Test
  public void linkStaticDataSource() {
    component(ACME, "link", href(ACME + "/about"));
    assertEquals("/about.html",
        context.request().adaptTo(LinkStaticDataSource.class).getHref());
  }

  @Test
  public void buttonStaticDataSource() {
    component(ACME, "button", href(ACME + "/about#team"));
    assertEquals("/about.html#team",
        context.request().adaptTo(ButtonStaticDataSource.class).getHref());
  }

  @Test
  public void buttonStaticDataSourceKeepsASyntheticButtonsWrittenLink()
      throws ComponentConfigurationException {
    Resource resource = component(SHORT, "card", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    Resource buttonResource = context.create().resource(resource.getPath() + "/button",
        href(SHORT + "/about"));
    KestrosButtonImpl button = new KestrosButtonImpl(buttonResource, dataSource, "button",
        "buttonElement");
    assertEquals("/about", button.getHref());

    Resource synthetic = button.toSyntheticResource(context.resourceResolver(),
        resource.getPath());
    context.request().setResource(synthetic);
    assertEquals("/about", context.request().adaptTo(ButtonStaticDataSource.class).getHref());
  }

  @Test
  public void imageStaticDataSource() {
    Map<String, Object> properties = href(SHORT + "/about");
    properties.put("imagePath", "/content/assets/photo.jpg");
    component(SHORT, "image", properties);
    assertEquals("/about", context.request().adaptTo(ImageStaticDataSource.class).getHref());
  }

  @Test
  public void kestrosButtonImpl() throws ComponentConfigurationException {
    component(SHORT, "card", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    Resource buttonResource = context.create().resource(
        SHORT + "/index/jcr:content/card/button", href(SHORT + "/about/team.html"));
    assertEquals("/about/team",
        new KestrosButtonImpl(buttonResource, dataSource, "button", "buttonElement").getHref());
  }

  @Test
  public void kestrosImageImpl() throws ComponentConfigurationException {
    component(ACME, "card", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    Map<String, Object> properties = href(ACME + "/about");
    properties.put("imagePath", "/content/assets/photo.jpg");
    Resource imageResource = context.create().resource(ACME + "/index/jcr:content/card/image",
        properties);
    assertEquals("/about.html",
        new KestrosImageImpl(imageResource, dataSource, "image", "imageElement",
            assetRetrievalService).getHref());
  }

  @Test
  public void kestrosButtonGroupImpl() throws ComponentConfigurationException {
    Resource group = component(ACME, "buttons", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    context.create().resource(group.getPath() + "/first", href(ACME + "/about"));
    context.create().resource(group.getPath() + "/second", href(ACME + "/about/team?x=1"));
    List<KestrosButton> buttons = new KestrosButtonGroupImpl(group, dataSource, "buttonGroup",
        "buttonGroupElement").getButtonsElements();
    assertEquals("/about.html", buttons.get(0).getHref());
    assertEquals("/about/team.html?x=1", buttons.get(1).getHref());
  }

  @Test
  public void kestrosLinkImpl() throws ComponentConfigurationException {
    component(ACME, "breadcrumbs", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    assertEquals("/about.html",
        new KestrosLinkImpl(page(ACME + "/about"), dataSource, "crumb", "about").getHref());
  }

  @Test
  public void kestrosCardImpl() throws ComponentConfigurationException {
    component(SHORT, "cards", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    KestrosButtonGroup buttonGroup = new KestrosCardImpl(page(SHORT + "/about"), "Read more",
        dataSource, "card", "card").getButtonGroupElement();
    assertEquals("/about", buttonGroup.getButtonsElements().get(0).getHref());
  }

  @Test
  public void cardPageDataSource() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("pagePath", ACME + "/about");
    component(ACME, "pageCard", properties);
    KestrosButtonGroup buttonGroup = context.request().adaptTo(CardPageDataSource.class)
        .getButtonGroupElement();
    assertEquals("/about.html", buttonGroup.getButtonsElements().get(0).getHref());
  }

  @Test
  public void linkListChildPageDataSource() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("pagesPath", ACME + "/about");
    component(ACME, "links", properties);
    List<KestrosLink> links = context.request().adaptTo(LinkListChildPageDataSource.class)
        .getLinkElements();
    assertEquals(1, links.size());
    assertEquals("/about/team.html", links.get(0).getHref());
  }

  // D-CMS-136: text, image and button links to a file keep its extension on author and on
  // published pages with .html on (acme) or off (short); page links keep the site's ending.

  private void assertEveryLinkKind(String site, String target, String expected)
      throws ComponentConfigurationException {
    String name = "kind" + componentCount++;
    Map<String, Object> properties = href(target);
    properties.put("imagePath", "/content/assets/photo.jpg");

    component(site, name + "link", properties);
    assertEquals("text link " + target, expected,
        context.request().adaptTo(LinkStaticDataSource.class).getHref());
    component(site, name + "image", properties);
    assertEquals("image link " + target, expected,
        context.request().adaptTo(ImageStaticDataSource.class).getHref());
    component(site, name + "button", properties);
    assertEquals("button link " + target, expected,
        context.request().adaptTo(ButtonStaticDataSource.class).getHref());

    Resource card = component(site, name + "card", new HashMap<>());
    CardListStaticDataSource dataSource = context.request().adaptTo(
        CardListStaticDataSource.class);
    Resource buttonResource = context.create().resource(card.getPath() + "/button",
        properties);
    assertEquals("button element " + target, expected,
        new KestrosButtonImpl(buttonResource, dataSource, "button", "buttonElement").getHref());
    Resource imageResource = context.create().resource(card.getPath() + "/image", properties);
    assertEquals("image element " + target, expected,
        new KestrosImageImpl(imageResource, dataSource, "image", "imageElement",
            assetRetrievalService).getHref());
    context.create().resource(card.getPath() + "/buttons/first", properties);
    List<KestrosButton> buttons = new KestrosButtonGroupImpl(
        context.resourceResolver().getResource(card.getPath() + "/buttons"), dataSource,
        "buttonGroup", "buttonGroupElement").getButtonsElements();
    assertEquals("button group " + target, expected, buttons.get(0).getHref());
  }

  @Test
  public void pdfLinksKeepTheirExtension() throws ComponentConfigurationException {
    assertEveryLinkKind(ACME, ACME + "/files/report.pdf", "/files/report.pdf");
    assertEveryLinkKind(SHORT, SHORT + "/files/report.pdf?page=2", "/files/report.pdf?page=2");
    assertEveryLinkKind(AUTHOR, AUTHOR + "/files/report.pdf", AUTHOR + "/files/report.pdf");
    assertEveryLinkKind(ACME, "/content/dam/report.pdf#p3", "/content/dam/report.pdf#p3");
  }

  @Test
  public void jpgLinksKeepTheirExtension() throws ComponentConfigurationException {
    assertEveryLinkKind(ACME, ACME + "/files/photo.jpg", "/files/photo.jpg");
    assertEveryLinkKind(SHORT, SHORT + "/files/photo.jpg", "/files/photo.jpg");
    assertEveryLinkKind(AUTHOR, "/content/dam/photo.jpg", "/content/dam/photo.jpg");
  }

  @Test
  public void zipLinksKeepTheirExtension() throws ComponentConfigurationException {
    assertEveryLinkKind(ACME, "/content/dam/archive.zip", "/content/dam/archive.zip");
    assertEveryLinkKind(SHORT, SHORT + "/files/archive.zip#v2", "/files/archive.zip#v2");
    assertEveryLinkKind(AUTHOR, AUTHOR + "/files/archive.zip", AUTHOR + "/files/archive.zip");
  }

  @Test
  public void pageLinksKeepTheSiteEnding() throws ComponentConfigurationException {
    assertEveryLinkKind(ACME, ACME + "/about", "/about.html");
    assertEveryLinkKind(SHORT, SHORT + "/about.html", "/about");
    assertEveryLinkKind(AUTHOR, AUTHOR + "/about", AUTHOR + "/about.html");
  }
}
