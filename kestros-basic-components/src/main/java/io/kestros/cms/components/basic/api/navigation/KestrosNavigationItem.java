package io.kestros.cms.components.basic.api.navigation;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.KestrosContainerElement;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.resource.Resource;

public interface KestrosNavigationItem extends KestrosLink, KestrosContainerElement {
  String RESOURCE_TYPE = "/libs/kestros/commons/components/navigation/navigation-item";

  @Nonnull
  @Override
  default String getComponentResourceType() {
    return RESOURCE_TYPE;
  }

  /**
   * Whether this item links to the page being requested, so a view can mark it as the current
   * page (Bootstrap {@code active}, Bulma {@code is-active}). Only the item whose link is the
   * requested page counts; an item for a section above it does not. Same rule as
   * {@link KestrosTopNavigationItem#isActive()}.
   *
   * @return True when the item's href equals the current request URI.
   */
  @Nonnull
  default Boolean isActive() {
    if (getRequest() != null) {
      String currentPath = getRequest().getRequestURI();
      String linkPath = getHref();
      if (linkPath != null && !linkPath.isBlank()) {
        return linkPath.equals(currentPath);
      }
    }
    return Boolean.FALSE;
  }

  @Nonnull
  List<KestrosNavigationItem> getNavigationItems();

  @Nonnull
  default List<Resource> getNavigationItemLinks() {
    List<KestrosNavigationItem> navigationItems = getNavigationItems();
    List<Resource> resources = new ArrayList<>(navigationItems.size());
    for (KestrosNavigationItem item : navigationItems) {
      resources.add(item.getResource());
    }
    return resources;
  }

  @Nonnull
  default List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(getNavigationItems());
  }
}
