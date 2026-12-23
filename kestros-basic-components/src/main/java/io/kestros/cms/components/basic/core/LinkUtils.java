package io.kestros.cms.components.basic.core;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;

/**
 * Writes the links components render.
 *
 * <p>On author (and anywhere outside a published site) an internal link keeps its full path and
 * ends in {@code .html}. On a published page (the current resource is under
 * {@code /public/sites/<site>}) a link into the same site drops the {@code /public/sites/<site>}
 * prefix, and a link into another site is written as that site's Public address plus the short
 * path. Each site's settings are read from its published root's {@code jcr:content}:
 * {@link #PUBLIC_ADDRESS_PROPERTY} and {@link #LINKS_END_IN_HTML_PROPERTY}.
 *
 * <p>A link to a file (its last path segment already has an extension other than {@code .html},
 * such as {@code /content/dam/report.pdf}) keeps its extension: {@code .html} is never added to
 * it and the site's {@code .html} setting does not touch it. Only its path is shortened.
 */
public class LinkUtils {

  /** Site root property holding the address the published site is served at. */
  public static final String PUBLIC_ADDRESS_PROPERTY = "kes:publicAddress";

  /** Site root property: whether published links end in {@code .html}. True when absent. */
  public static final String LINKS_END_IN_HTML_PROPERTY = "kes:linksEndInHtml";

  private static final String HTML_EXTENSION = ".html";
  private static final String PUBLIC_SITES_ROOT = "/public/sites/";
  private static final String CONTENT_SITES_ROOT = "/content/sites/";
  private static final String SYNTHETICS_ROOT = "/synthetics";

  @Nonnull
  public static boolean isLinkExternal(@Nonnull String value) {
    return StringUtils.isNotEmpty(value) && !value.startsWith("/");
  }

  /**
   * Appends {@code .html} to an internal path.
   *
   * @param value Link value.
   * @return The value, with {@code .html} appended when it is internal, does not end in it and
   *     does not link to a file (a last path segment with another extension, such as
   *     {@code .pdf}).
   * @deprecated Use {@link #getLink(String, Resource)}, which writes published links short and
   *     keeps query strings and anchors after the extension.
   */
  @Deprecated
  @Nullable
  public static String getLink(@Nullable String value) {
    if (value == null) {
      return null;
    }
    if (isLinkExternal(value)) {
      return value;
    } else {
      if (value.endsWith(".html") || hasFileExtension(value.substring(0, suffixStart(value)))) {
        return value;
      } else {
        return value + ".html";
      }
    }
  }

  /**
   * Writes a link for the page the current resource renders on.
   *
   * <p>External links (not starting with {@code /}) are returned unchanged. Query strings and
   * anchors are kept, after the extension.
   *
   * @param value Link value, as authored or as a page path.
   * @param currentResource Resource the link renders from. Under {@code /public/sites/<site>} the
   *     link is written for the published site; anywhere else it keeps its full path.
   * @return The written link, or null when the value is null.
   */
  @Nullable
  public static String getLink(@Nullable String value, @Nullable Resource currentResource) {
    if (value == null) {
      return null;
    }
    if (isLinkExternal(value)) {
      return value;
    }
    final int suffixStart = suffixStart(value);
    final String path = value.substring(0, suffixStart);
    final String suffix = value.substring(suffixStart);

    final String currentSite = currentResource != null
                               ? publishedSiteName(contextPath(currentResource.getPath()))
                               : null;
    if (currentSite == null) {
      return withHtml(path) + suffix;
    }

    final String linkSite = linkedSiteName(path);
    if (linkSite == null) {
      return withHtml(path) + suffix;
    }
    final ValueMap settings = publishedSiteSettings(currentResource.getResourceResolver(),
        linkSite);
    final String shortPath = shortPath(path, linkSite);
    if (linkSite.equals(currentSite)) {
      return withLinkEnding(shortPath, settings) + suffix;
    }
    final String publicAddress = settings != null
                                 ? settings.get(PUBLIC_ADDRESS_PROPERTY, String.class)
                                 : null;
    if (StringUtils.isBlank(publicAddress)) {
      return withHtml(path) + suffix;
    }
    return StringUtils.removeEnd(publicAddress.trim(), "/") + withLinkEnding(shortPath, settings)
           + suffix;
  }

  /**
   * Reads a link property off a resource and writes it with {@link #getLink(String, Resource)}.
   *
   * <p>A synthetic resource (under {@code /synthetics}) carries a link its element already wrote
   * when it was built, so its value is returned as stored. Writing it a second time would turn a
   * short {@code /about} back into {@code /about.html}.
   *
   * @param resource Resource holding the link.
   * @param propertyName Property the link is stored in.
   * @return The written link, or null when the property is not set.
   */
  @Nullable
  public static String readLink(@Nonnull Resource resource, @Nonnull String propertyName) {
    final String value = resource.getValueMap().get(propertyName, String.class);
    if (isSynthetic(resource)) {
      return value;
    }
    return getLink(value, resource);
  }

  private static boolean isSynthetic(@Nonnull Resource resource) {
    final String path = resource.getPath();
    return path.equals(SYNTHETICS_ROOT) || path.startsWith(SYNTHETICS_ROOT + "/");
  }

  /**
   * The content path a resource stands for: a synthetic resource's path is its real parent's path
   * under {@code /synthetics}.
   */
  @Nonnull
  private static String contextPath(@Nonnull String path) {
    if (path.startsWith(SYNTHETICS_ROOT + "/")) {
      return path.substring(SYNTHETICS_ROOT.length());
    }
    return path;
  }

  private static int suffixStart(@Nonnull String value) {
    final int query = value.indexOf('?');
    final int anchor = value.indexOf('#');
    if (query < 0) {
      return anchor < 0 ? value.length() : anchor;
    }
    return anchor < 0 ? query : Math.min(query, anchor);
  }

  @Nonnull
  private static String withHtml(@Nonnull String path) {
    return path.endsWith(HTML_EXTENSION) || hasFileExtension(path) ? path : path + HTML_EXTENSION;
  }

  /**
   * Whether a path links to a file: its last segment ends in an extension other than
   * {@code .html} ({@code .pdf}, {@code .jpg}, {@code .zip}, {@code .mp3} ...). An extension must
   * follow a name and hold at least one letter, so a dotted page name such as {@code release-1.2}
   * is still a page.
   *
   * @param path Link path, without query string or anchor.
   * @return true when the path ends in a file extension other than {@code .html}.
   */
  private static boolean hasFileExtension(@Nonnull String path) {
    final String segment = path.substring(path.lastIndexOf('/') + 1);
    final int dot = segment.lastIndexOf('.');
    if (dot <= 0) {
      return false;
    }
    final String extension = segment.substring(dot + 1);
    return !"html".equals(extension) && extension.matches("[A-Za-z0-9]*[A-Za-z][A-Za-z0-9]*");
  }

  @Nonnull
  private static String withLinkEnding(@Nonnull String shortPath, @Nullable ValueMap settings) {
    if ("/".equals(shortPath) || hasFileExtension(shortPath)) {
      return shortPath;
    }
    final boolean endInHtml = settings == null
                              || settings.get(LINKS_END_IN_HTML_PROPERTY, Boolean.TRUE);
    return endInHtml ? withHtml(shortPath) : StringUtils.removeEnd(shortPath, HTML_EXTENSION);
  }

  /** Name of the published site a path is in, or null when it is not under one. */
  @Nullable
  private static String publishedSiteName(@Nonnull String path) {
    return siteName(path, PUBLIC_SITES_ROOT);
  }

  /** Name of the site a link points into, published or authored, or null. */
  @Nullable
  private static String linkedSiteName(@Nonnull String path) {
    final String published = siteName(path, PUBLIC_SITES_ROOT);
    return published != null ? published : siteName(path, CONTENT_SITES_ROOT);
  }

  @Nullable
  private static String siteName(@Nonnull String path, @Nonnull String sitesRoot) {
    if (!path.startsWith(sitesRoot)) {
      return null;
    }
    final String rest = path.substring(sitesRoot.length());
    final int end = rest.indexOf('/');
    final String name = StringUtils.removeEnd(end < 0 ? rest : rest.substring(0, end),
        HTML_EXTENSION);
    return name.isEmpty() ? null : name;
  }

  /** The path below the site root, starting with {@code /}; {@code /} for the root itself. */
  @Nonnull
  private static String shortPath(@Nonnull String path, @Nonnull String siteName) {
    final String sitesRoot = path.startsWith(PUBLIC_SITES_ROOT) ? PUBLIC_SITES_ROOT
                                                                : CONTENT_SITES_ROOT;
    final String rest = path.substring((sitesRoot + siteName).length());
    if (rest.isEmpty() || HTML_EXTENSION.equals(rest) || "/".equals(rest)) {
      return "/";
    }
    return rest;
  }

  /** The published site root's settings, or null when that site was never published. */
  @Nullable
  private static ValueMap publishedSiteSettings(@Nonnull ResourceResolver resourceResolver,
      @Nonnull String siteName) {
    final Resource siteContent = resourceResolver.getResource(
        PUBLIC_SITES_ROOT + siteName + "/jcr:content");
    return siteContent != null ? siteContent.getValueMap() : null;
  }

}
