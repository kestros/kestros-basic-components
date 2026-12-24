package io.kestros.cms.components.basic.core.structure.section;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.structure.KestrosSection;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class SectionStaticDataSource extends BaseContainerSlingModelDataSource
    implements KestrosSection {

  @Nullable
  @Override
  public String getBackgroundImage() {
    // todo look up asset.
    // The section dialog writes backgroundImagePath; backgroundImage is the older name.
    String path = getResource().getValueMap().get("backgroundImagePath", String.class);
    if (path != null) {
      return path;
    }
    return getResource().getValueMap().get("backgroundImage", String.class);
  }

  @Override
  public boolean isParallax() {
    return getResource().getValueMap().get("parallax", false);
  }

  @Nullable
  @Override
  public String getParallaxSpeed() {
    return getResource().getValueMap().get("parallaxSpeed", String.class);
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return List.of();
  }
}
