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
import io.kestros.cms.components.basic.core.BaseContainerDataSourceComponent;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/**
 * Component that renders an accordion panel from the data its datasource supplies.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class AccordionPanelDataSourceComponent
    extends BaseContainerDataSourceComponent<KestrosAccordionPanel>
    implements KestrosAccordionPanel {

  /**
   * The panel's child resources, read from its data: an authored panel's JCR children, or the
   * child components a code-built panel carries on its synthetic resource.
   *
   * @return The panel's child resources.
   */
  @Nonnull
  @Override
  public List<Resource> getChildren() {
    return getComponentData().getChildren();
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return getComponentData().getChildElements();
  }

  @Nullable
  @Override
  public String getTitle() {
    return getComponentData().getTitle();
  }

  @Nonnull
  @Override
  public Boolean isExpanded() {
    return getComponentData().isExpanded();
  }

  @Nonnull
  @Override
  public Boolean isDisabled() {
    return getComponentData().isDisabled();
  }

  @Nullable
  @Override
  public String getAriaLabel() {
    return getComponentData().getAriaLabel();
  }
}
