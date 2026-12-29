package io.kestros.cms.components.basic.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class LinkUtilsTest {

  @Rule
  public SlingContext context = new SlingContext();

  private Resource publishedAcme;
  private Resource publishedShort;
  private Resource author;

  @Before
  public void setUp() {
    // acme: published, Public address set, .html switch absent (on by default).
    publishedAcme = site("/public/sites/acme", "https://acme.com", null);
    // short: published with the .html switch off.
    publishedShort = site("/public/sites/short", "https://short.example/", false);
    // other: published with a Public address and the switch on.
    site("/public/sites/other", "https://other.com/", true);
    // noaddress: published, no Public address.
    site("/public/sites/noaddress", null, null);
    // never: authored only, never published.
    site("/content/sites/never", "https://never.example", null);
    author = site("/content/sites/acme", "https://acme.com", null);
  }

  private Resource site(String path, String publicAddress, Boolean linksEndInHtml) {
    context.create().resource(path);
    Map<String, Object> properties = new HashMap<>();
    if (publicAddress != null) {
      properties.put(LinkUtils.PUBLIC_ADDRESS_PROPERTY, publicAddress);
    }
    if (linksEndInHtml != null) {
      properties.put(LinkUtils.LINKS_END_IN_HTML_PROPERTY, linksEndInHtml);
    }
    context.create().resource(path + "/jcr:content", properties);
    return context.create().resource(path + "/index/jcr:content/component");
  }

  @Test
  public void sameSiteOnPublishedWithHtmlOn() {
    assertEquals("/about.html", LinkUtils.getLink("/public/sites/acme/about", publishedAcme));
    assertEquals("/about/team.html",
        LinkUtils.getLink("/public/sites/acme/about/team.html", publishedAcme));
  }

  @Test
  public void sameSiteOnPublishedWithHtmlOff() {
    assertEquals("/about", LinkUtils.getLink("/public/sites/short/about", publishedShort));
    assertEquals("/about", LinkUtils.getLink("/public/sites/short/about.html", publishedShort));
  }

  @Test
  public void sameSiteAuthoredPathOnPublishedIsShortened() {
    assertEquals("/about.html", LinkUtils.getLink("/content/sites/acme/about", publishedAcme));
  }

  @Test
  public void sameSiteRootIsSlash() {
    assertEquals("/", LinkUtils.getLink("/public/sites/acme", publishedAcme));
    assertEquals("/", LinkUtils.getLink("/public/sites/acme.html", publishedAcme));
    assertEquals("/#top", LinkUtils.getLink("/public/sites/short#top", publishedShort));
  }

  @Test
  public void crossSiteWithPublicAddress() {
    assertEquals("https://other.com/news.html",
        LinkUtils.getLink("/public/sites/other/news", publishedAcme));
    assertEquals("https://acme.com/about.html",
        LinkUtils.getLink("/public/sites/acme/about", publishedShort));
  }

  @Test
  public void crossSiteUsesTheLinkedSitesHtmlSwitch() {
    assertEquals("https://short.example/news",
        LinkUtils.getLink("/public/sites/short/news", publishedAcme));
  }

  @Test
  public void crossSiteWithoutPublicAddressKeepsFullPath() {
    assertEquals("/public/sites/noaddress/news.html",
        LinkUtils.getLink("/public/sites/noaddress/news", publishedAcme));
  }

  @Test
  public void crossSiteNeverPublishedKeepsFullPath() {
    assertEquals("/public/sites/never/news.html",
        LinkUtils.getLink("/public/sites/never/news", publishedAcme));
    assertEquals("/content/sites/never/news.html",
        LinkUtils.getLink("/content/sites/never/news", publishedAcme));
  }

  @Test
  public void authorPathUnchanged() {
    assertEquals("/content/sites/acme/about.html",
        LinkUtils.getLink("/content/sites/acme/about", author));
    assertEquals("/content/sites/acme/about.html",
        LinkUtils.getLink("/content/sites/acme/about.html", author));
    assertEquals("/content/sites/other/news.html",
        LinkUtils.getLink("/content/sites/other/news", author));
    assertEquals("/public/sites/other/news.html",
        LinkUtils.getLink("/public/sites/other/news", author));
  }

  @Test
  public void pathOutsideAnySiteKeepsFullPath() {
    assertEquals("/content/dam/file.html", LinkUtils.getLink("/content/dam/file", publishedAcme));
  }

  @Test
  public void nullResourceKeepsFullPath() {
    assertEquals("/public/sites/acme/about.html",
        LinkUtils.getLink("/public/sites/acme/about", null));
  }

  @Test
  public void externalLinkUntouched() {
    assertEquals("https://example.com/a?b=c#d",
        LinkUtils.getLink("https://example.com/a?b=c#d", publishedAcme));
    assertEquals("mailto:info@example.com",
        LinkUtils.getLink("mailto:info@example.com", author));
    assertEquals("#section", LinkUtils.getLink("#section", publishedAcme));
  }

  @Test
  public void queryStringKept() {
    assertEquals("/about.html?tab=1", LinkUtils.getLink("/public/sites/acme/about?tab=1",
        publishedAcme));
    assertEquals("/about?tab=1", LinkUtils.getLink("/public/sites/short/about?tab=1",
        publishedShort));
    assertEquals("/content/sites/acme/about.html?tab=1",
        LinkUtils.getLink("/content/sites/acme/about?tab=1", author));
  }

  @Test
  public void anchorKeptAfterTheExtension() {
    assertEquals("/about.html#x", LinkUtils.getLink("/public/sites/acme/about#x", publishedAcme));
    assertEquals("/about#x", LinkUtils.getLink("/public/sites/short/about.html#x",
        publishedShort));
    assertEquals("https://other.com/news.html?a=1#x",
        LinkUtils.getLink("/public/sites/other/news?a=1#x", publishedAcme));
    assertEquals("/content/sites/acme/about.html#x",
        LinkUtils.getLink("/content/sites/acme/about#x", author));
    assertEquals("/content/sites/acme/about.html#x?y",
        LinkUtils.getLink("/content/sites/acme/about#x?y", author));
  }

  @Test
  public void nullValue() {
    assertNull(LinkUtils.getLink(null, publishedAcme));
  }

  @Test
  public void syntheticResourceReadsAsItsContentPath() {
    Resource synthetic = context.create().resource(
        "/synthetics/public/sites/acme/index/jcr:content/component/buttonElement");
    assertEquals("/about.html", LinkUtils.getLink("/public/sites/acme/about", synthetic));
  }

  @Test
  public void readLinkWritesAStoredLink() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("href", "/public/sites/short/about");
    Resource resource = context.create().resource(
        "/public/sites/short/index/jcr:content/button", properties);
    assertEquals("/about", LinkUtils.readLink(resource, "href"));
    assertNull(LinkUtils.readLink(resource, "missing"));
  }

  @Test
  public void readLinkKeepsASyntheticResourcesLinkAsWritten() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("href", "/about");
    Resource synthetic = context.create().resource(
        "/synthetics/public/sites/short/index/jcr:content/card/buttonElement", properties);
    assertEquals("/about", LinkUtils.readLink(synthetic, "href"));
  }

  @Test
  @SuppressWarnings("deprecation")
  public void oldSignatureUnchanged() {
    assertNull(LinkUtils.getLink(null));
    assertEquals("/content/page.html", LinkUtils.getLink("/content/page"));
    assertEquals("/content/page.html", LinkUtils.getLink("/content/page.html"));
    assertEquals("/public/sites/acme/about.html", LinkUtils.getLink("/public/sites/acme/about"));
    assertEquals("https://example.com", LinkUtils.getLink("https://example.com"));
  }

  // D-CMS-136: a link to a file keeps its extension; .html is never added to it.

  @Test
  public void filesKeepTheirExtensionOnAuthor() {
    assertEquals("/content/x.pdf", LinkUtils.getLink("/content/x.pdf", author));
    assertEquals("/content/x.pdf?y=1", LinkUtils.getLink("/content/x.pdf?y=1", author));
    assertEquals("/content/x.pdf#a", LinkUtils.getLink("/content/x.pdf#a", author));
    assertEquals("/content/dam/photo.jpg", LinkUtils.getLink("/content/dam/photo.jpg", author));
    assertEquals("/content/dam/files/archive.zip",
        LinkUtils.getLink("/content/dam/files/archive.zip", author));
    assertEquals("/content/sites/acme/files/report.pdf",
        LinkUtils.getLink("/content/sites/acme/files/report.pdf", author));
    assertEquals("/content/page.html", LinkUtils.getLink("/content/page", author));
    assertEquals("/content/page.html", LinkUtils.getLink("/content/page.html", author));
  }

  @Test
  public void filesKeepTheirExtensionOnPublishedPages() {
    for (Resource current : new Resource[]{publishedAcme, publishedShort}) {
      assertEquals("/content/x.pdf", LinkUtils.getLink("/content/x.pdf", current));
      assertEquals("/content/x.pdf?y=1", LinkUtils.getLink("/content/x.pdf?y=1", current));
      assertEquals("/content/x.pdf#a", LinkUtils.getLink("/content/x.pdf#a", current));
      assertEquals("/content/dam/photo.jpg",
          LinkUtils.getLink("/content/dam/photo.jpg", current));
      assertEquals("/content/dam/archive.zip",
          LinkUtils.getLink("/content/dam/archive.zip", current));
    }
    assertEquals("/files/report.pdf",
        LinkUtils.getLink("/public/sites/acme/files/report.pdf", publishedAcme));
    assertEquals("/files/photo.jpg?w=200",
        LinkUtils.getLink("/content/sites/acme/files/photo.jpg?w=200", publishedAcme));
    assertEquals("/files/archive.zip#v2",
        LinkUtils.getLink("/public/sites/short/files/archive.zip#v2", publishedShort));
    assertEquals("https://other.com/files/report.pdf",
        LinkUtils.getLink("/public/sites/other/files/report.pdf", publishedShort));
    assertEquals("https://short.example/files/photo.jpg",
        LinkUtils.getLink("/public/sites/short/files/photo.jpg", publishedAcme));
    assertEquals("/content/sites/never/files/archive.zip",
        LinkUtils.getLink("/content/sites/never/files/archive.zip", publishedAcme));
  }

  @Test
  public void pagesStillGetTheSiteEnding() {
    assertEquals("/about.html", LinkUtils.getLink("/public/sites/acme/about", publishedAcme));
    assertEquals("/about", LinkUtils.getLink("/public/sites/short/about.html", publishedShort));
    assertEquals("/release-1.2.html",
        LinkUtils.getLink("/public/sites/acme/release-1.2", publishedAcme));
    assertEquals("/content/sites/acme/release-1.2.html",
        LinkUtils.getLink("/content/sites/acme/release-1.2", author));
    assertEquals("/content/sites/acme/.hidden.html",
        LinkUtils.getLink("/content/sites/acme/.hidden", author));
  }

  @Test
  @SuppressWarnings("deprecation")
  public void oldSignatureKeepsFileExtensions() {
    assertEquals("/content/x.pdf", LinkUtils.getLink("/content/x.pdf"));
    assertEquals("/content/x.pdf?y=1", LinkUtils.getLink("/content/x.pdf?y=1"));
    assertEquals("/content/x.pdf#a", LinkUtils.getLink("/content/x.pdf#a"));
    assertEquals("/content/dam/photo.jpg", LinkUtils.getLink("/content/dam/photo.jpg"));
    assertEquals("/content/dam/archive.zip", LinkUtils.getLink("/content/dam/archive.zip"));
    assertEquals("/content/page.html", LinkUtils.getLink("/content/page"));
  }
}
