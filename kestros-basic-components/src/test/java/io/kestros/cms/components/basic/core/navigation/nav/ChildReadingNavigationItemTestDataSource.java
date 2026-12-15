package io.kestros.cms.components.basic.core.navigation.nav;

import io.kestros.cms.components.basic.api.navigation.KestrosNavigationItem;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/**
 * Test datasource whose navigation items are the item's child resources, standing in for a
 * datasource that supplies sub-items (such as Lorem).
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class ChildReadingNavigationItemTestDataSource extends NavigationItemStaticDataSource {

  @Nonnull
  @Override
  public List<KestrosNavigationItem> getNavigationItems() {
    List<KestrosNavigationItem> items = new ArrayList<>();
    for (Resource child : getResource().getChildren()) {
      KestrosNavigationItem item = child.adaptTo(NavigationItemStaticDataSource.class);
      if (item != null) {
        items.add(item);
      }
    }
    return items;
  }
}
