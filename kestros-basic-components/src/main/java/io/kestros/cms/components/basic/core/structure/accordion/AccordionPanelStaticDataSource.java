package io.kestros.cms.components.basic.core.structure.accordion;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.structure.KestrosAccordionPanel;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.componenttypes.api.exceptions.InvalidComponentTypeException;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class AccordionPanelStaticDataSource extends BaseContainerSlingModelDataSource
    implements KestrosAccordionPanel {

  /**
   * The panel resource's own child components: JCR children for an authored panel, and the child
   * components a code-built panel carries on its synthetic resource. A child with no component
   * type is left out, since it cannot be rendered.
   *
   * @return The panel's child component resources.
   */
  @Nonnull
  @Override
  public List<Resource> getChildren() {
    List<Resource> children = new ArrayList<>();
    for (Resource child : getResource().getChildren()) {
      if (hasComponentType(child)) {
        children.add(child);
      }
    }
    return children;
  }

  private static boolean hasComponentType(@Nonnull Resource child) {
    BaseComponent component = child.adaptTo(BaseComponent.class);
    if (component == null) {
      return false;
    }
    try {
      component.getComponentType();
      return true;
    } catch (InvalidComponentTypeException e) {
      return false;
    }
  }

  /**
   * Always empty: the panel's children are read from its resource by {@link #getChildren()}.
   *
   * @return An empty list.
   */
  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>();
  }

  /**
   * The panel's id on the page. An accordion uses it to open and close this panel and no other, so
   * a panel without a stored id gets one made from its path: the same on every load, different for
   * every panel, and free of the characters a CSS selector cannot hold.
   *
   * @return The stored id, or one made from the panel's path.
   */
  @Nonnull
  @Override
  public String getId() {
    final String storedId = super.getId();
    if (StringUtils.isNotBlank(storedId)) {
      return storedId;
    }
    return "panel-" + UUID.nameUUIDFromBytes(
        getResource().getPath().getBytes(StandardCharsets.UTF_8));
  }

  @Nullable
  @Override
  public String getTitle() {
    return getResource().getValueMap().get("panelTitle", String.class);
  }

  @Nonnull
  @Override
  public Boolean isExpanded() {
    return getResource().getValueMap().get("panelExpanded", false);
  }

  @Nonnull
  @Override
  public Boolean isDisabled() {
    return getResource().getValueMap().get("panelDisabled", false);
  }

  @Nullable
  @Override
  public String getAriaLabel() {
    return getResource().getValueMap().get("panelAriaLabel", String.class);
  }
}