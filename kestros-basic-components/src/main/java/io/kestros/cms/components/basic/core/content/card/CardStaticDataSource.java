package io.kestros.cms.components.basic.core.content.card;

import io.kestros.cms.assets.api.services.AssetRetrievalService;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.components.basic.core.LinkUtils;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.heading.KestrosHeadingImpl;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class CardStaticDataSource extends BaseContainerSlingModelDataSource implements KestrosCard {

  @OSGiService
  @Optional
  private AssetRetrievalService assetRetrievalService;

  @Nullable
  @Override
  public String getDescription() {
    return getResource().getValueMap().get("description", String.class);
  }

  /**
   * The card's own Link, or where its button leads when it has none. A card in a list is read back
   * from a resource that carries where the card leads. The Link and Button Link fields save a page's
   * path without its extension, so both are returned as links. A Button Link without a Button Text is
   * not a button, so it leads nowhere.
   */
  @Nullable
  @Override
  public String getLinkHref() {
    ValueMap properties = getResource().getValueMap();
    String linkHref = properties.get("linkHref", String.class);
    if (StringUtils.isBlank(linkHref)) {
      if (getResource().getChild("buttonGroupElement") != null) {
        linkHref = KestrosCard.super.getLinkHref();
      } else if (StringUtils.isNotBlank(properties.get("text", String.class))) {
        // Read from the card itself: its picture is listed among its buttons, before the button.
        linkHref = properties.get("href", String.class);
      }
    }
    return StringUtils.isBlank(linkHref) ? null : LinkUtils.getLink(linkHref);
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    Resource titleResource = getResource().getChild("titleElement");
    if (titleResource == null) {
      titleResource = getResource();
    }
    String headingText = titleResource.getValueMap().get("headingText", String.class);
    if (StringUtils.isBlank(headingText)) {
      return null;
    }
    // Content authored before the level was required may carry no headingType. Reading it through
    // KestrosHeadingImpl(Resource) threw on the missing value and the whole title vanished from
    // the card with no error anywhere.
    String headingType = CardHeadingType.resolve(titleResource);
    try {
      return new KestrosHeadingImpl(headingText, headingType, this, "title", "titleElement");
    } catch (ComponentConfigurationException e) {
      return null;
    }
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    try {
      Resource imageResource = getResource().getChild("imageElement");
      if (imageResource == null) {
        imageResource = getResource();
      }
      return new KestrosImageImpl(imageResource, this,
              "image",
              "imageElement", assetRetrievalService);
    } catch (ComponentConfigurationException e) {
      return null;
    }
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    Resource buttonGroupResource = getResource().getChild("buttonGroupElement");
    try {
      if (buttonGroupResource != null) {
        KestrosButtonGroup storedGroup = new KestrosButtonGroupImpl(buttonGroupResource,
                this, "buttonGroup", "buttonGroupElement");
        for (KestrosButton button : storedGroup.getButtonsElements()) {
          if (StringUtils.isNotBlank(button.getText())) {
            return storedGroup;
          }
        }
        return null;
      }
      // A link stored on the card without a button label would print an empty button.
      List<KestrosButton> buttons = new ArrayList<>();
      for (KestrosButton button : new KestrosButtonGroupImpl(getResource(),
              this, "buttonGroup", "buttonGroupElement").getButtonsElements()) {
        if (StringUtils.isNotBlank(button.getText())) {
          buttons.add(button);
        }
      }
      if (buttons.isEmpty()) {
        return null;
      }
      return new KestrosButtonGroupImpl(buttons,
              this, "buttonGroup", "buttonGroupElement");
    } catch (ComponentConfigurationException e) {
      return null;
    }
  }


}