package io.kestros.cms.components.basic.core.structure.section;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.structure.KestrosSection;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class SectionStaticDataSource extends BaseContainerSlingModelDataSource
    implements KestrosSection {

  /** Property the Section dialog's Background Image field saves. */
  static final String BACKGROUND_IMAGE_PATH = "backgroundImagePath";
  /** Property older content carries the background image under. */
  static final String LEGACY_BACKGROUND_IMAGE = "backgroundImage";

  /**
   * The section's background image path. The Section dialog saves it as {@code backgroundImagePath},
   * which is read first; {@code backgroundImage} is still read because existing content uses it
   * (basic-components-sample's section page). Reading only {@code backgroundImage} made the
   * dialog's Background Image field do nothing (#2754).
   *
   * @return The authored background image path, or null when neither property is set.
   */
  @Nullable
  @Override
  public String getBackgroundImage() {
    // todo look up asset.
    final ValueMap properties = getResource().getValueMap();
    final String fromDialog = properties.get(BACKGROUND_IMAGE_PATH, String.class);
    if (StringUtils.isNotBlank(fromDialog)) {
      return fromDialog;
    }
    return properties.get(LEGACY_BACKGROUND_IMAGE, String.class);
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return List.of();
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
}
