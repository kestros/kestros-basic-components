package io.kestros.cms.components.basic.core.content.buttongroup;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.resource.Resource;

public class KestrosButtonGroupImpl extends BaseContainerSyntheticResource implements
                                                                           KestrosButtonGroup {

  private List<KestrosButton> buttons;
  private final List<ComponentVariation> buttonVariations;

  public KestrosButtonGroupImpl(@Nonnull final List<KestrosButton> buttons,
      @Nonnull BaseSlingModelDataSource dataSource,
      String resourcePrefix,
      String forcedResourceName) throws
      ComponentConfigurationException {
    super(dataSource, resourcePrefix,
        forcedResourceName);
    this.buttons = new ArrayList<>(buttons);
    this.buttonVariations = dataSource.getElementVariations("button", KestrosButton.RESOURCE_TYPE);
  }

  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  public KestrosButtonGroupImpl(@Nonnull Resource buttonResource,
      @Nonnull BaseSlingModelDataSource dataSource,
      String resourcePrefix,
      String forcedResourceName) throws
      ComponentConfigurationException {
    super(dataSource, resourcePrefix,
        forcedResourceName);
    this.buttonVariations = dataSource.getElementVariations("button", KestrosButton.RESOURCE_TYPE);
    final List<KestrosButton> childButtons = new ArrayList<>();
    for (Resource childResource : getStoredButtons(buttonResource, dataSource)) {
      childButtons.add(new KestrosButtonImpl(childResource, dataSource,
          "button",
          childResource.getName()));
    }
    if (buttonResource.getValueMap().get("href", String.class) != null) {
      //In case of single button defined as button group.
      childButtons.add(new KestrosButtonImpl(buttonResource, dataSource,
          "button",
          "buttonElement"));
    }
    this.buttons = childButtons;
    if (this.buttons.isEmpty()) {
      throw new ComponentConfigurationException("Button Group must have at least one button.");
    }
  }

  /**
   * Resources the buttons are read from. A component that holds its button itself, such as a card,
   * can also store its title, image or text. Its layout prints those children, buttons included, so
   * they are only read as a button group when all of them are buttons.
   */
  @Nonnull
  private static List<Resource> getStoredButtons(@Nonnull Resource buttonResource,
      @Nonnull BaseSlingModelDataSource dataSource) {
    boolean isStoredOnComponent = buttonResource.getPath().equals(
        dataSource.getResource().getPath());
    List<Resource> storedButtons = new ArrayList<>();
    for (Resource childResource : buttonResource.getChildren()) {
      if (isStoredOnComponent && !childResource.isResourceType(KestrosButton.RESOURCE_TYPE)) {
        return new ArrayList<>();
      }
      storedButtons.add(childResource);
    }
    return storedButtons;
  }

  @Nonnull
  @Override
  public List<KestrosButton> getButtonsElements() {
    return new ArrayList<>(buttons);
  }

  @Nonnull
  @Override
  public List<ComponentVariation> getButtonVariations() {
    return new ArrayList<>(buttonVariations);
  }
}
