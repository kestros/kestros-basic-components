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

package io.kestros.cms.components.basic.core.structure.accordion;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.structure.KestrosAccordionPanel;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/**
 * Datasource that builds an accordion panel from the resource it is adapted from.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class AccordionPanelStaticDataSource extends BaseContainerSlingModelDataSource
    implements KestrosAccordionPanel {

  /**
   * The panel resource's own children: JCR children for an authored panel, and the child
   * components a code-built panel carries on its synthetic resource.
   *
   * @return The panel's child resources.
   */
  @Nonnull
  @Override
  public List<Resource> getChildren() {
    List<Resource> children = new ArrayList<>();
    for (Resource child : getResource().getChildren()) {
      children.add(child);
    }
    return children;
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

  @Nullable
  @Override
  public String getTitle() {
    return getResource().getValueMap().get("panelTitle", String.class);
  }

  @Nonnull
  @Override
  public Boolean isExpanded() {
    return getResource().getValueMap().get("panelExpanded", Boolean.FALSE);
  }

  @Nonnull
  @Override
  public Boolean isDisabled() {
    return getResource().getValueMap().get("panelDisabled", Boolean.FALSE);
  }

  @Nullable
  @Override
  public String getAriaLabel() {
    return getResource().getValueMap().get("panelAriaLabel", String.class);
  }
}
