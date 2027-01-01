package io.kestros.cms.components.basic.core.content.card;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.core.BaseContainerDataSourceComponent;
import io.kestros.commons.structuredslingmodels.annotation.KestrosProperty;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class CardDataSourceComponent extends
        BaseContainerDataSourceComponent<KestrosCard> implements KestrosCard {

  private String description;
  private KestrosHeading title;
  private KestrosImage image;
  private KestrosButtonGroup buttonGroup;


  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    if (title == null) {
      title = getComponentData().getTitleElement();
    }
    return title;
  }

  @Nullable
  @Override
  public String getDescription() {
    if (description == null) {
      description = getComponentData().getDescription();
    }
    return description;
  }

  @KestrosProperty(jcrPropertyName = "linkHref",
          defaultValue = "(empty)",
          description = "The link only works when the card's layout uses it.",
          configurable = true)
  @Nullable
  @Override
  public String getLinkHref() {
    return getComponentData().getLinkHref();
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    if (image == null) {
      image = getComponentData().getImageElement();
    }
    return image;
  }


  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    if (buttonGroup == null) {
      buttonGroup = getComponentData().getButtonGroupElement();
    }
    return buttonGroup;
  }


}