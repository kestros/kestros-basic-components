/*
 *      Copyright (C) 2020  Kestros, Inc.
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package io.kestros.cms.components.basic.core.content.buttongroup;

import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.button.ButtonStaticDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/**
 * Datasource that builds a button group from the resource it is adapted from.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class ButtonGroupStaticDataSource extends BaseContainerSlingModelDataSource
    implements KestrosButtonGroup {

  @Nonnull
  @Override
  public List<KestrosButton> getButtonsElements() {
    List<KestrosButton> buttons = new ArrayList<>();
    for (Resource childResource : getResource().getChildren()) {
      KestrosButton button = childResource.adaptTo(ButtonStaticDataSource.class);
      if (button != null) {
        buttons.add(button);
      }
    }
    return new ArrayList<>(buttons);
  }


  /**
   * Variations applied to the buttons in the group.
   *
   * @return Variations applied to the buttons in the group.
   */
  @Nonnull
  @Override
  public List<ComponentVariation> getButtonVariations() {
    try {
      return getElementVariations("buttonVariations", KestrosButton.RESOURCE_TYPE);
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }
}
